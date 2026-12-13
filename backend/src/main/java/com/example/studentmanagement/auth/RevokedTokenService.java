package com.example.studentmanagement.auth;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 注销凭证黑名单：注销时写入当前凭证的 jti，认证拦截器据此让凭证立即失效。
 */
@Service
@RequiredArgsConstructor
public class RevokedTokenService {

    private final RevokedTokenMapper revokedTokenMapper;

    public boolean isRevoked(String jti) {
        return revokedTokenMapper.exists(
                Wrappers.<RevokedToken>lambdaQuery().eq(RevokedToken::getJti, jti));
    }

    /**
     * 写入黑名单并顺手清理已过期记录，避免表无限增长。
     */
    @Transactional
    public void revoke(String jti, Instant expiresAt) {
        revokedTokenMapper.delete(
                Wrappers.<RevokedToken>lambdaQuery().lt(RevokedToken::getExpiresAt, LocalDateTime.now()));
        RevokedToken revokedToken = new RevokedToken();
        revokedToken.setJti(jti);
        revokedToken.setExpiresAt(LocalDateTime.ofInstant(expiresAt, ZoneId.systemDefault()));
        revokedTokenMapper.insert(revokedToken);
    }
}
