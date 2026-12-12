package com.example.studentmanagement.enrollment;

import java.math.BigDecimal;

/**
 * 「我的成绩」中的一条：带课程、学期、学分与授课教师，score 为 null 表示待录入。
 */
public record MyGradeItem(
        Long enrollmentId,
        Long offeringId,
        String courseCode,
        String courseName,
        BigDecimal credits,
        String termName,
        String teacherName,
        Integer score) {
}
