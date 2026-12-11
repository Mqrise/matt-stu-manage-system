package com.example.studentmanagement.course;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程的数据访问入口。
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {
}
