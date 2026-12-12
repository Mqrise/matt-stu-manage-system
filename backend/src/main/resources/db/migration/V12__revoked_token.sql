-- 注销登录：被注销 JWT 的黑名单，jti 唯一；记录到期后由注销时的惰性清理物理删除，不做软删除。
CREATE TABLE revoked_token (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    jti        VARCHAR(64) NOT NULL,
    expires_at DATETIME    NOT NULL,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_revoked_token_jti (jti),
    KEY idx_revoked_token_expires_at (expires_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;
