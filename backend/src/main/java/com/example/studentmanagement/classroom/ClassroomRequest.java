package com.example.studentmanagement.classroom;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 新增与修改班级的请求体。
 */
@Getter
@Setter
public class ClassroomRequest {

    @NotBlank(message = "班级名称不能为空")
    @Size(max = 50, message = "班级名称不能超过 50 个字符")
    private String name;

    @Size(max = 20, message = "年级不能超过 20 个字符")
    private String grade;

    @Size(max = 50, message = "班主任不能超过 50 个字符")
    private String headTeacher;
}
