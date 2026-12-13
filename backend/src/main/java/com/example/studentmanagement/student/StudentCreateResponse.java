package com.example.studentmanagement.student;

import java.time.LocalDate;

/**
 * 新增学生的响应：在列表字段之上返回自动开通登录账号时的初始密码，
 * 未自动建号（显式关闭或改为绑定已有账号）时 initialPassword 为 null。
 */
public record StudentCreateResponse(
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
        String accountUsername,
        String initialPassword) {

    public static StudentCreateResponse of(StudentResponse student, String initialPassword) {
        return new StudentCreateResponse(
                student.id(),
                student.studentNo(),
                student.name(),
                student.gender(),
                student.classId(),
                student.className(),
                student.status(),
                student.phone(),
                student.enrollmentDate(),
                student.userAccountId(),
                student.accountUsername(),
                initialPassword);
    }
}
