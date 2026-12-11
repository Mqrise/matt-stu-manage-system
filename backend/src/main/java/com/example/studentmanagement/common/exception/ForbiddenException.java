package com.example.studentmanagement.common.exception;

/**
 * 已登录但角色或数据范围不允许访问该资源。
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
