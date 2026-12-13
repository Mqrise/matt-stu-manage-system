package com.example.studentmanagement.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.auth.UserAccount;
import com.example.studentmanagement.auth.UserAccountMapper;
import com.example.studentmanagement.common.api.PageResponse;
import com.example.studentmanagement.common.api.SortWhitelist;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import com.example.studentmanagement.student.Student;
import com.example.studentmanagement.student.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户账号维护：管理员的增删改查与密码重置，以及账号本人修改密码。
 */
@Service
@RequiredArgsConstructor
public class UserService {

    /** 用户列表允许的排序字段。 */
    private static final Map<String, SFunction<UserAccount, ?>> SORTS = Map.of(
            "id", UserAccount::getId,
            "username", UserAccount::getUsername,
            "displayName", UserAccount::getDisplayName,
            "role", UserAccount::getRole,
            "enabled", UserAccount::getEnabled);

    /** 已被未删除学生档案引用的账号 id：用一次子查询完成 unbound 筛选，避免逐行判断。 */
    private static final String BOUND_ACCOUNT_SUBQUERY =
            "select user_account_id from student where deleted = 0 and user_account_id is not null";

    private final UserAccountMapper userAccountMapper;

    private final StudentMapper studentMapper;

    private final PasswordEncoder passwordEncoder;

    public PageResponse<UserResponse> list(UserAccountQuery query) {
        String keyword = StringUtils.hasText(query.getKeyword()) ? query.getKeyword().trim() : null;
        LambdaQueryWrapper<UserAccount> wrapper = Wrappers.<UserAccount>lambdaQuery()
                .and(keyword != null, w -> w
                        .like(UserAccount::getUsername, keyword)
                        .or()
                        .like(UserAccount::getDisplayName, keyword))
                .eq(query.getRole() != null, UserAccount::getRole, query.getRole())
                .notInSql(Boolean.TRUE.equals(query.getUnbound()), UserAccount::getId, BOUND_ACCOUNT_SUBQUERY);
        SortWhitelist.apply(wrapper, query, SORTS, UserAccount::getId);
        IPage<UserAccount> page = userAccountMapper.selectPage(
                new Page<>(query.getPage(), query.getSize()), wrapper);
        Set<Long> boundAccountIds = boundAccountIds(page.getRecords());
        return PageResponse.from(page.convert(
                account -> toResponse(account, boundAccountIds.contains(account.getId()))));
    }

    public UserResponse create(CreateUserRequest request) {
        String username = request.username().trim();
        boolean exists = userAccountMapper.exists(
                Wrappers.<UserAccount>lambdaQuery().eq(UserAccount::getUsername, username));
        if (exists) {
            throw new ConflictException("用户名已存在");
        }

        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        account.setDisplayName(request.name().trim());
        account.setRole(Role.valueOf(request.role()));
        account.setEnabled(true);
        account.setDeleted(0);
        userAccountMapper.insert(account);
        return toResponse(account, false);
    }

    public UserResponse update(Long id, UpdateUserRequest request, AuthenticatedUser currentUser) {
        UserAccount account = requireAccount(id);
        if (id.equals(currentUser.id()) && !Boolean.TRUE.equals(request.enabled())) {
            throw new ConflictException("不能禁用当前登录账号");
        }
        account.setDisplayName(request.name().trim());
        account.setRole(Role.valueOf(request.role()));
        account.setEnabled(request.enabled());
        userAccountMapper.updateById(account);
        return toResponse(account, boundAccountIds(List.of(account)).contains(account.getId()));
    }

    public void delete(Long id, AuthenticatedUser currentUser) {
        requireAccount(id);
        if (id.equals(currentUser.id())) {
            throw new ConflictException("不能删除当前登录账号");
        }
        userAccountMapper.deleteById(id);
    }

    public void resetPassword(Long id, String newPassword) {
        UserAccount account = requireAccount(id);
        updatePasswordHash(account.getId(), newPassword);
    }

    /**
     * 当前账号修改自己的密码。原密码不匹配时返回 false，由控制器转换为 400 响应。
     */
    public boolean changeOwnPassword(Long accountId, ChangePasswordRequest request) {
        UserAccount account = requireAccount(accountId);
        if (!passwordEncoder.matches(request.oldPassword(), account.getPasswordHash())) {
            return false;
        }
        updatePasswordHash(account.getId(), request.newPassword());
        return true;
    }

    private void updatePasswordHash(Long id, String rawPassword) {
        UserAccount update = new UserAccount();
        update.setId(id);
        update.setPasswordHash(passwordEncoder.encode(rawPassword));
        userAccountMapper.updateById(update);
    }

    private UserAccount requireAccount(Long id) {
        UserAccount account = userAccountMapper.selectById(id);
        if (account == null) {
            throw new ResourceNotFoundException("用户不存在");
        }
        return account;
    }

    private static UserResponse toResponse(UserAccount account, boolean boundStudent) {
        return new UserResponse(
                account.getId(),
                account.getUsername(),
                account.getDisplayName(),
                account.getRole(),
                account.getEnabled(),
                boundStudent);
    }

    /**
     * 一次批量查出本页学生账号里已被未删除学生档案引用的账号 id，避免逐行查询。
     */
    private Set<Long> boundAccountIds(List<UserAccount> accounts) {
        Set<Long> studentAccountIds = accounts.stream()
                .filter(account -> account.getRole() == Role.STUDENT)
                .map(UserAccount::getId)
                .collect(Collectors.toSet());
        if (studentAccountIds.isEmpty()) {
            return Set.of();
        }
        return studentMapper.selectList(Wrappers.<Student>lambdaQuery()
                        .select(Student::getUserAccountId)
                        .in(Student::getUserAccountId, studentAccountIds)).stream()
                .map(Student::getUserAccountId)
                .collect(Collectors.toSet());
    }
}
