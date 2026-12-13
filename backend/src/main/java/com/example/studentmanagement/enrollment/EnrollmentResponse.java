package com.example.studentmanagement.enrollment;

import java.time.LocalDateTime;

/**
 * 选课记录的接口返回体：带学生学号与姓名，供开课名单直接展示。
 */
public record EnrollmentResponse(
        Long id,
        Long offeringId,
        Long studentId,
        String studentNo,
        String studentName,
        LocalDateTime enrolledAt) {
}
