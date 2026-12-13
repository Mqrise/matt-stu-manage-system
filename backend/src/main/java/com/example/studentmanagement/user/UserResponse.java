package com.example.studentmanagement.user;

import com.example.studentmanagement.auth.Role;

/**
 * 用户账号列表与详情返回体：不包含密码哈希等敏感字段。
 * boundStudent 表示该账号是否已被某个未删除的学生档案绑定，非学生账号恒为 false。
 */
public record UserResponse(
        Long id,
        String username,
        String name,
        Role role,
        Boolean enabled,
        boolean boundStudent) {
}
