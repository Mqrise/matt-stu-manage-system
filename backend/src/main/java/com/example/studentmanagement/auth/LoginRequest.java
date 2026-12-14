package com.example.studentmanagement.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求体：管理员、教师、学生共用同一个登录入口。
 * role 为登录页所选身份（ADMIN / TEACHER / STUDENT），为空时不校验身份与账号角色是否一致。
 */
public record LoginRequest(
        @NotBlank(message = "用户名不能为空") String username,
        @NotBlank(message = "密码不能为空") String password,
        String role) {
}
