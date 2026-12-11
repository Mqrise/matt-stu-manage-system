package com.example.studentmanagement.auth;

/**
 * 登录响应：JWT 与有效期（秒），前端据此存放凭证并在过期后重新登录。
 */
public record LoginResponse(String token, String tokenType, long expiresIn) {
}
