package com.example.studentmanagement.student;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生档案：只保存当前所属班级，可关联一个登录账号。
 */
@Data
@TableName("student")
public class Student {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String studentNo;

    private String name;

    private Gender gender;

    private Long classId;

    private StudentStatus status;

    private String phone;

    private LocalDate enrollmentDate;

    /**
     * 关联的登录账号，null 表示未绑定。更新时允许置空（解绑），
     * 因此需要显式声明「null 也参与更新」，MyBatis-Plus 默认会忽略 null 字段。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long userAccountId;

    private Integer deleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
