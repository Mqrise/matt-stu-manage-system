package com.example.studentmanagement;

import com.jayway.jsonpath.JsonPath;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 注销登录与令牌即时失效的 API 层集成测试：验证注销后当前凭证立即失效、
 * 同一账号的其它凭证与其它账号的凭证不受影响，以及未登录或重复注销返回 401。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LogoutApiTest {

    private static final String ADMIN_USERNAME = "admin";

    private static final String PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Test
    void 注销成功后原凭证访问受保护接口返回401() throws Exception {
        String token = login(ADMIN_USERNAME);

        mockMvc.perform(logoutRequest(token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void 同一账号的其它凭证在注销后仍可用() throws Exception {
        String firstToken = login(ADMIN_USERNAME);
        String secondToken = login(ADMIN_USERNAME);

        mockMvc.perform(logoutRequest(firstToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/me").header("Authorization", "Bearer " + secondToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(ADMIN_USERNAME));
    }

    @Test
    void 注销一个账号的凭证不影响其它账号() throws Exception {
        String otherToken = login(createAccount("logout-teacher", "注销教师", "TEACHER"));
        String adminToken = login(ADMIN_USERNAME);

        mockMvc.perform(logoutRequest(adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/me").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("logout-teacher"));
    }

    @Test
    void 未携带凭证注销返回401() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void 伪造凭证注销返回401() throws Exception {
        mockMvc.perform(logoutRequest("forged.token.value"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void 重复注销返回401() throws Exception {
        String token = login(ADMIN_USERNAME);
        mockMvc.perform(logoutRequest(token)).andExpect(status().isNoContent());

        mockMvc.perform(logoutRequest(token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void 登录签发的凭证带唯一jti() throws Exception {
        String firstJti = jtiOf(login(ADMIN_USERNAME));
        String secondJti = jtiOf(login(ADMIN_USERNAME));

        assertThat(firstJti).isNotBlank();
        assertThat(secondJti).isNotBlank();
        assertThat(firstJti).isNotEqualTo(secondJti);
    }

    @Test
    void 注销时清理已过期的黑名单记录() throws Exception {
        jdbcTemplate.update("insert into revoked_token (jti, expires_at) values (?, ?)",
                "expired-jti-before-logout", Timestamp.from(Instant.now().minusSeconds(3600)));

        mockMvc.perform(logoutRequest(login(ADMIN_USERNAME)))
                .andExpect(status().isNoContent());

        Integer expiredLeft = jdbcTemplate.queryForObject(
                "select count(*) from revoked_token where expires_at < now()", Integer.class);
        assertThat(expiredLeft).isZero();
    }

    private MockHttpServletRequestBuilder logoutRequest(String token) {
        return post("/api/auth/logout").header("Authorization", "Bearer " + token);
    }

    private String createAccount(String username, String displayName, String role) {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        jdbcTemplate.update("insert into user_account (username, password_hash, display_name, role, enabled) "
                + "values (?, ?, ?, ?, 1)", username, passwordHash, displayName, role);
        return username;
    }

    private String login(String username) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private String jtiOf(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return claims.getId();
    }
}
