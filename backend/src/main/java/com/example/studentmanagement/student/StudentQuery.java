package com.example.studentmanagement.student;

import com.example.studentmanagement.common.api.PageQuery;
import lombok.Getter;
import lombok.Setter;

/**
 * 学生列表的查询条件：关键字模糊匹配姓名或学号，班级与学籍状态可选筛选。
 */
@Getter
@Setter
public class StudentQuery extends PageQuery {

    private String keyword;

    private Long classId;

    private StudentStatus status;
}
