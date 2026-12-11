package com.example.studentmanagement.course;

import java.math.BigDecimal;

/**
 * 课程接口返回体。
 */
public record CourseResponse(Long id, String code, String name, BigDecimal credits) {

    public static CourseResponse from(Course course) {
        return new CourseResponse(course.getId(), course.getCode(), course.getName(), course.getCredits());
    }
}
