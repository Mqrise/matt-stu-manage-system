package com.example.studentmanagement.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一错误响应体：所有非 2xx 响应都使用该结构，不使用成功外壳。
 */
@Getter
@AllArgsConstructor
public class ApiError {

    /** 稳定的机器可读错误码，例如 NOT_FOUND、INVALID_PARAMETER。 */
    private final String code;

    /** 可直接展示给用户的错误说明。 */
    private final String message;

    /** 补充信息，例如字段校验失败的字段与原因；没有时为 null。 */
    private final Object details;
}
