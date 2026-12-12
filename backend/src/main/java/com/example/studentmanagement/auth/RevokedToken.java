package com.example.studentmanagement.auth;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 已注销 JWT 的黑名单记录：凭证的 jti 一旦写入，在到期前都视为无效。
 */
@Data
@TableName("revoked_token")
public class RevokedToken {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String jti;

    private LocalDateTime expiresAt;
}
