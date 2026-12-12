package com.example.studentmanagement.auth;

import java.time.Instant;

/**
 * 已通过验签的 JWT 内容：用户名、唯一标识与到期时刻。
 */
public record ParsedToken(String username, String jti, Instant expiresAt) {
}
