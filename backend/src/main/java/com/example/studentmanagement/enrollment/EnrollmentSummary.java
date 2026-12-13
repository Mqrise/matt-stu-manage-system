package com.example.studentmanagement.enrollment;

/**
 * 学生详情里的选课与成绩行：课程编号、课程名称、学期名称与成绩，成绩为 null 表示待录入。
 */
public record EnrollmentSummary(
        Long offeringId,
        String courseCode,
        String courseName,
        String termName,
        Integer score) {
}
