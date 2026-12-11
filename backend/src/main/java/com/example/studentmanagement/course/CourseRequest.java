package com.example.studentmanagement.course;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 课程新增与修改共用的请求体：学分必须大于 0 且不超过 20。
 */
public record CourseRequest(
        @NotBlank(message = "课程编号不能为空")
        @Size(max = 30, message = "课程编号长度不能超过 30")
        String code,

        @NotBlank(message = "课程名称不能为空")
        @Size(max = 100, message = "课程名称长度不能超过 100")
        String name,

        @NotNull(message = "学分不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "学分必须大于 0")
        @DecimalMax(value = "20", message = "学分不能超过 20")
        BigDecimal credits) {
}
