package com.example.studentmanagement.enrollment;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 选课记录的数据访问入口。
 */
@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {
}
