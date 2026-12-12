package com.example.studentmanagement.offering;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 开课：某学期内为某门课程安排一位授课教师与选课容量，课程 + 学期 + 教师唯一。
 */
@Data
@TableName("offering")
public class Offering {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private Long termId;

    private Long teacherId;

    private Integer capacity;

    private Integer deleted;
}
