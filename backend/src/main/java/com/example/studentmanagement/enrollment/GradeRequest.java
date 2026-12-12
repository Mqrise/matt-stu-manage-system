package com.example.studentmanagement.enrollment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 教师批量提交成绩的请求体：每条记录指明学生与 0 到 100 的整数成绩，覆盖式写入、不保留历史。
 */
public record GradeRequest(
        @NotEmpty(message = "成绩列表不能为空")
        @Valid
        List<GradeItem> grades) {

    /**
     * 单条成绩：学生必须是该开课下的选课学生，成绩缺失或越界都按参数不合法处理。
     */
    public record GradeItem(
            @NotNull(message = "学生不能为空")
            Long studentId,

            @NotNull(message = "成绩不能为空")
            @Min(value = 0, message = "成绩必须在 0 到 100 之间")
            @Max(value = 100, message = "成绩必须在 0 到 100 之间")
            Integer score) {
    }
}
