package com.example.studentmanagement.classroom;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级：学生只保存当前所属班级，名称全局唯一。
 */
@Data
@TableName("classroom")
public class Classroom {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 年级，例如「2024 级」，可为空。 */
    private String grade;

    /** 班主任姓名（文本），可为空。 */
    private String headTeacher;

    private Integer deleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
