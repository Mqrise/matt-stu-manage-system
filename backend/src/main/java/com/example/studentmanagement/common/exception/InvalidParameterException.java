package com.example.studentmanagement.common.exception;

import lombok.Getter;

import java.util.Map;

/**
 * 请求参数不合法（例如排序字段不在白名单内），由全局异常处理器转成 400 与 INVALID_PARAMETER。
 */
@Getter
public class InvalidParameterException extends RuntimeException {

    private final Map<String, String> details;

    public InvalidParameterException(String message, Map<String, String> details) {
        super(message);
        this.details = details;
    }
}
