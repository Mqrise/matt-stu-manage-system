package com.example.studentmanagement.common.exception;

/**
 * 业务冲突，例如唯一键重复、班级下仍有学生。
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
