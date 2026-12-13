package com.example.studentmanagement.enrollment;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 选课记录的数据访问入口。
 */
@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {

    /**
     * 含软删除行的查询：退课后复选要把原记录恢复，而不是插入新行（唯一键覆盖软删除行）。
     */
    @Select("SELECT id, student_id, offering_id, score, deleted, created_at, updated_at FROM enrollment "
            + "WHERE student_id = #{studentId} AND offering_id = #{offeringId}")
    Enrollment selectIncludingDeleted(@Param("studentId") Long studentId, @Param("offeringId") Long offeringId);

    /**
     * 恢复软删除的选课记录，并刷新时间戳，让选课时间反映本次复选。
     */
    @Update("UPDATE enrollment SET deleted = 0, created_at = NOW(), updated_at = NOW() WHERE id = #{id}")
    int restoreIncludingDeleted(@Param("id") Long id);
}
