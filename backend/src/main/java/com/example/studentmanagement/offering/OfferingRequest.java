package com.example.studentmanagement.offering;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 开课新增与修改共用的请求体：课程、学期、授课教师必填，容量必须大于 0。
 */
public record OfferingRequest(
        @NotNull(message = "课程不能为空")
        Long courseId,

        @NotNull(message = "学期不能为空")
        Long termId,

        @NotNull(message = "授课教师不能为空")
        Long teacherId,

        @NotNull(message = "容量不能为空")
        @Min(value = 1, message = "容量必须大于 0")
        Integer capacity) {
}
