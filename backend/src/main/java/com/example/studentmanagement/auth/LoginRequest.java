package com.example.studentmanagement.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求体：管理员、教师、学生共用同一个登录入口。
 */
public record LoginRequest(
        @NotBlank(message = "用户名不能为空") String username,
        @NotBlank(message = "密码不能为空") String password) {
}
