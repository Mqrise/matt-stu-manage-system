package com.example.studentmanagement.common.web;

import com.example.studentmanagement.common.api.ApiError;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.InvalidParameterException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import com.example.studentmanagement.common.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 全局异常处理器：把所有异常转换为统一的 {code, message, details} 响应体与正确的 HTTP 状态码。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 未知路径：既覆盖没有对应处理器的路径，也覆盖静态资源托管下找不到文件的路径
     * （前端路由由静态资源解析器回退到 index.html，不会走到这里）。
     */
    @ExceptionHandler({ResourceNotFoundException.class, NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ApiError> handleNotFound(Exception ex) {
        String message = ex instanceof ResourceNotFoundException ? ex.getMessage() : "请求的资源不存在";
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("NOT_FOUND", message, null));
    }

    /**
     * 未登录、凭证无效或已过期。登录失败也使用该状态码与统一文案。
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError("UNAUTHORIZED", ex.getMessage(), null));
    }

    /**
     * 已登录但角色或数据范围不允许访问。
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiError> handleForbidden(ForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiError("FORBIDDEN", ex.getMessage(), null));
    }

    /**
     * 唯一键重复或业务状态冲突，例如删除仍有学生的班级。
     */
    @ExceptionHandler({ConflictException.class, DuplicateKeyException.class})
    public ResponseEntity<ApiError> handleConflict(Exception ex) {
        String message = ex instanceof ConflictException ? ex.getMessage() : "数据已存在";
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("CONFLICT", message, null));
    }

    /**
     * 查询参数或表单字段校验失败，例如 page=0、size=101。
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiError> handleBindException(BindException ex) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getFieldErrors()) {
            details.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_PARAMETER", "请求参数不合法", details));
    }

    /**
     * 请求参数不合法，例如排序字段不在白名单内或排序方向不是 asc/desc。
     */
    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<ApiError> handleInvalidParameter(InvalidParameterException ex) {
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_PARAMETER", ex.getMessage(), ex.getDetails()));
    }

    /**
     * 查询参数类型无法转换，例如 page=abc。
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        Map<String, String> details = Collections.singletonMap(ex.getName(), "参数格式不正确");
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_PARAMETER", "请求参数不合法", details));
    }

    /**
     * 请求体无法解析，例如成绩传了小数或非数字字符串。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_PARAMETER", "请求参数不合法", null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
        log.error("未处理的异常", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError("INTERNAL_ERROR", "服务器内部错误", null));
    }
}
