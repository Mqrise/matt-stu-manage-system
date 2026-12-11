package com.example.studentmanagement.classroom;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 班级的数据访问入口。
 */
@Mapper
public interface ClassroomMapper extends BaseMapper<Classroom> {
}
