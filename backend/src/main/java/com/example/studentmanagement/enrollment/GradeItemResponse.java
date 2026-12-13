package com.example.studentmanagement.enrollment;

/**
 * 开课成绩单中的一条：对应一条选课记录的成绩，score 为 null 表示待录入。
 */
public record GradeItemResponse(
        Long enrollmentId,
        Long studentId,
        String studentNo,
        String studentName,
        Integer score) {
}
