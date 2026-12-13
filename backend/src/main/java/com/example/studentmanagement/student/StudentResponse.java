package com.example.studentmanagement.student;

import java.time.LocalDate;

/**
 * 学生列表与详情响应，className 为所属班级名称，accountUsername 为已绑定登录账号的用户名。
 */
public record StudentResponse(
        Long id,
        String studentNo,
        String name,
        Gender gender,
        Long classId,
        String className,
        StudentStatus status,
        String phone,
        LocalDate enrollmentDate,
        Long userAccountId,
        String accountUsername) {
}
