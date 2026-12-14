package com.example.studentmanagement.auth;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.InvalidParameterException;
import com.example.studentmanagement.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * 登录校验与账号查询。账号不存在、密码错误、账号被禁用都返回同一个 401 文案；
 * 登录页选定身份与账号角色不一致时返回 403，并提示应选择的身份。
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String LOGIN_FAILED_MESSAGE = "用户名或密码错误";

    private static final String ROLE_MISMATCH_MESSAGE = "该账号是%s账号，请选择「%s」身份登录";

    /**
     * 账号不存在时仍执行一次 BCrypt 比对，避免通过响应耗时判断账号是否存在。
     */
    private static final String DUMMY_PASSWORD_HASH =
            "$2a$10$m4SrbocBYfRPKgvJgp5qsOnSaCM9LyoVBgW0/wrdsBYD923SE8Ssa";

    private final UserAccountMapper userAccountMapper;

    private final PasswordEncoder passwordEncoder;

    /**
     * 登录页选定了身份时，账号角色必须与所选身份一致，否则拒绝登录并提示应选择的身份。
     * role 为空表示不校验身份（兼容不传身份的调用方）。
     */
    public UserAccount authenticate(String username, String password, String role) {
        UserAccount account = findByUsername(username);
        String passwordHash = account == null ? DUMMY_PASSWORD_HASH : account.getPasswordHash();
        boolean passwordMatches = passwordEncoder.matches(password, passwordHash);
        if (account == null || !Boolean.TRUE.equals(account.getEnabled()) || !passwordMatches) {
            throw new UnauthorizedException(LOGIN_FAILED_MESSAGE);
        }
        if (role != null && !role.isBlank()) {
            Role expectedRole = parseRole(role);
            if (account.getRole() != expectedRole) {
                String roleLabel = labelOf(account.getRole());
                throw new ForbiddenException(String.format(ROLE_MISMATCH_MESSAGE, roleLabel, roleLabel));
            }
        }
        return account;
    }

    private Role parseRole(String role) {
        try {
            return Role.valueOf(role.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidParameterException("登录身份不合法", null);
        }
    }

    private String labelOf(Role role) {
        return switch (role) {
            case ADMIN -> "管理员";
            case TEACHER -> "教师";
            case STUDENT -> "学生";
        };
    }

    /**
     * 供认证拦截器使用：凭证有效但账号已删除或被禁用时同样要求重新登录。
     */
    public UserAccount findActiveAccount(String username) {
        UserAccount account = findByUsername(username);
        if (account == null || !Boolean.TRUE.equals(account.getEnabled())) {
            throw new UnauthorizedException("登录凭证无效或已过期");
        }
        return account;
    }

    private UserAccount findByUsername(String username) {
        return userAccountMapper.selectOne(
                Wrappers.<UserAccount>lambdaQuery().eq(UserAccount::getUsername, username));
    }
}
