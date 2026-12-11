package com.example.studentmanagement.auth;

import java.util.Objects;

/**
 * 当前请求已认证的账号信息，由认证拦截器解析后放入请求属性。
 */
public record AuthenticatedUser(Long id, String username, String name, Role role) {

    public AuthenticatedUser {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(role, "role");
    }
}
