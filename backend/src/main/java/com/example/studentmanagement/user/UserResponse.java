package com.example.studentmanagement.user;

import com.example.studentmanagement.auth.Role;

/**
 * 用户账号列表与详情返回体：不包含密码哈希等敏感字段。
 */
public record UserResponse(Long id, String username, String name, Role role, Boolean enabled) {
}
