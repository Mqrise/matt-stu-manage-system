package com.example.studentmanagement.term;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * 学期：由管理员维护，名称唯一，含开学与结束日期。
 */
@Data
@TableName("term")
public class Term {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer deleted;
}
