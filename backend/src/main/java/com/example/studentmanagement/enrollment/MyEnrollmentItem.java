package com.example.studentmanagement.enrollment;

import com.example.studentmanagement.offering.OfferingResponse;

import java.time.LocalDateTime;

/**
 * 「我的选课」中的一条记录：可选开课尚无选课记录，enrollmentId 与 enrolledAt 为 null。
 */
public record MyEnrollmentItem(
        Long enrollmentId,
        LocalDateTime enrolledAt,
        OfferingResponse offering) {
}
