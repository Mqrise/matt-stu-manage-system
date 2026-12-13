package com.example.studentmanagement.auth;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户账号的数据访问入口。
 */
@Mapper
public interface UserAccountMapper extends BaseMapper<UserAccount> {

    /**
     * 含软删除行的用户名查询：用户名唯一键覆盖软删除行，
     * 只按未删除行判断会把冲突留到插入时才由数据库抛出。
     */
    @Select("SELECT id, username, password_hash, display_name, role, enabled, deleted FROM user_account "
            + "WHERE username = #{username}")
    UserAccount selectIncludingDeletedByUsername(@Param("username") String username);
}
