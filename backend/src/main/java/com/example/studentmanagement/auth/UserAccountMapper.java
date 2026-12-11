package com.example.studentmanagement.auth;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户账号的数据访问入口。
 */
@Mapper
public interface UserAccountMapper extends BaseMapper<UserAccount> {
}
