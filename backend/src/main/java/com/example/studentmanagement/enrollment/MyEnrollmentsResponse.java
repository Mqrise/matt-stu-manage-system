package com.example.studentmanagement.enrollment;

import java.util.List;

/**
 * 学生自查的选课视图：已选（学期未结束）、可选（学期未结束且尚未选）、
 * 历史（学期已结束的选课）。
 */
public record MyEnrollmentsResponse(
        List<MyEnrollmentItem> enrolled,
        List<MyEnrollmentItem> available,
        List<MyEnrollmentItem> history) {
}
