package com.example.studentmanagement.offering;

import java.math.BigDecimal;

/**
 * 开课接口返回体：带上课程编号与名称、学期与教师姓名，以及按选课表实时统计的容量使用情况。
 */
public record OfferingResponse(
        Long id,
        Long courseId,
        String courseCode,
        String courseName,
        BigDecimal credits,
        Long termId,
        String termName,
        Long teacherId,
        String teacherName,
        Integer capacity,
        Integer enrolled,
        boolean full) {
}
