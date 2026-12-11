package com.example.studentmanagement.common.exception;

/**
 * 请求的业务资源不存在，由全局异常处理器转换为 404。
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
