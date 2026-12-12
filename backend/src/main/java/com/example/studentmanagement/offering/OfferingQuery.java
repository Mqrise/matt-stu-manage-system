package com.example.studentmanagement.offering;

import com.example.studentmanagement.common.api.PageQuery;
import lombok.Getter;
import lombok.Setter;

/**
 * 开课列表查询参数：在通用分页参数上追加课程、学期与教师筛选；教师查询时教师条件被强制为本人。
 */
@Getter
@Setter
public class OfferingQuery extends PageQuery {

    private Long courseId;

    private Long termId;

    private Long teacherId;
}
