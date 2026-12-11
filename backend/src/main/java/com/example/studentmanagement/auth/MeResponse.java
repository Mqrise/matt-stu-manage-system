package com.example.studentmanagement.auth;

/**
 * 当前登录账号的展示信息，不包含密码等敏感字段。
 */
public record MeResponse(String username, String name, String role) {
}
