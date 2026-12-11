package com.example.studentmanagement.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 修改用户账号的请求体：用户名不可修改，因此不接收该字段。
 */
public record UpdateUserRequest(
        @NotBlank(message = "姓名不能为空")
        @Size(max = 50, message = "姓名长度不能超过 50 个字符")
        String name,

        @NotBlank(message = "角色不能为空")
        @Pattern(regexp = "ADMIN|TEACHER|STUDENT", message = "角色必须是 ADMIN、TEACHER 或 STUDENT")
        String role,

        @NotNull(message = "启用状态不能为空")
        Boolean enabled) {
}
