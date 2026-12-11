package com.example.studentmanagement.common.exception;

/**
 * 未通过认证：未携带凭证、凭证无效或已过期、登录凭证错误。
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
