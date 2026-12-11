package com.example.studentmanagement.term;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 学期新增与修改共用的请求体：起止日期必填，且开学日期必须早于结束日期。
 */
public record TermRequest(
        @NotBlank(message = "学期名称不能为空")
        @Size(max = 50, message = "学期名称长度不能超过 50")
        String name,

        @NotNull(message = "开始日期不能为空")
        LocalDate startDate,

        @NotNull(message = "结束日期不能为空")
        LocalDate endDate) {

    @AssertTrue(message = "开始日期必须早于结束日期")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || startDate.isBefore(endDate);
    }
}
