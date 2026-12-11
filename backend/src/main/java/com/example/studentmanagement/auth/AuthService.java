package com.example.studentmanagement.auth;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.studentmanagement.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 登录校验与账号查询。账号不存在、密码错误、账号被禁用都返回同一个 401 文案。
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String LOGIN_FAILED_MESSAGE = "用户名或密码错误";

    /**
     * 账号不存在时仍执行一次 BCrypt 比对，避免通过响应耗时判断账号是否存在。
     */
    private static final String DUMMY_PASSWORD_HASH =
            "$2a$10$m4SrbocBYfRPKgvJgp5qsOnSaCM9LyoVBgW0/wrdsBYD923SE8Ssa";

    private final UserAccountMapper userAccountMapper;

    private final PasswordEncoder passwordEncoder;

    public UserAccount authenticate(String username, String password) {
        UserAccount account = findByUsername(username);
        String passwordHash = account == null ? DUMMY_PASSWORD_HASH : account.getPasswordHash();
        boolean passwordMatches = passwordEncoder.matches(password, passwordHash);
        if (account == null || !Boolean.TRUE.equals(account.getEnabled()) || !passwordMatches) {
            throw new UnauthorizedException(LOGIN_FAILED_MESSAGE);
        }
        return account;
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
