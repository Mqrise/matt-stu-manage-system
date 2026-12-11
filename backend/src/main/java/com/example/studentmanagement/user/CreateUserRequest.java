package com.example.studentmanagement.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 新增用户账号的请求体：用户名唯一，角色限定为三类之一。
 */
public record CreateUserRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(max = 50, message = "用户名长度不能超过 50 个字符")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度需为 6-32 位")
        String password,

        @NotBlank(message = "姓名不能为空")
        @Size(max = 50, message = "姓名长度不能超过 50 个字符")
        String name,

        @NotBlank(message = "角色不能为空")
        @Pattern(regexp = "ADMIN|TEACHER|STUDENT", message = "角色必须是 ADMIN、TEACHER 或 STUDENT")
        String role) {
}
