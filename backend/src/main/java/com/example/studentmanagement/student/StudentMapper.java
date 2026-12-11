package com.example.studentmanagement.student;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学生档案的数据访问入口。
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}
