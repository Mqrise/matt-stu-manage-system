package com.example.studentmanagement.auth;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 注销凭证黑名单的数据访问入口。
 */
@Mapper
public interface RevokedTokenMapper extends BaseMapper<RevokedToken> {
}
