package com.example.studentmanagement.student;

import com.example.studentmanagement.enrollment.EnrollmentSummary;

import java.time.LocalDate;
import java.util.List;

/**
 * 学生详情响应：在列表字段之上回填该学生的选课与成绩，成绩为 null 表示待录入。
 */
public record StudentDetailResponse(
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
        List<EnrollmentSummary> enrollments) {

    public static StudentDetailResponse of(StudentResponse student, List<EnrollmentSummary> enrollments) {
        return new StudentDetailResponse(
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
                enrollments);
    }
}
