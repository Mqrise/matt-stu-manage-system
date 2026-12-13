package com.example.studentmanagement.auth;

import com.example.studentmanagement.common.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * 签发与校验 HS256 JWT，有效期来自配置（默认 2 小时），不提供 refresh token。
 */
@Service
public class JwtService {

    private final SecretKey key;

    private final long expirationSeconds;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-hours}") long expirationHours) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationSeconds = expirationHours * 3600;
    }

    public String issue(UserAccount account) {
        Instant now = Instant.now();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(account.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expirationSeconds)))
                .signWith(key)
                .compact();
    }

    /**
     * 解析凭证中的用户名、jti 与到期时刻；签名错误、格式错误、缺少 jti 或已过期都视为未通过认证。
     */
    public ParsedToken parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (claims.getId() == null || claims.getId().isBlank()) {
                throw new UnauthorizedException("登录凭证无效或已过期");
            }
            return new ParsedToken(claims.getSubject(), claims.getId(), claims.getExpiration().toInstant());
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("登录凭证无效或已过期");
        }
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
