package com.example.studentmanagement;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户账号管理的 API 层集成测试：覆盖新增与重置密码、自助改密、禁用与删除后的登录失效，
 * 以及越权访问与「不能禁用或删除自己」的保护规则。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserAccountApiTest {

    private static final String ADMIN_USERNAME = "admin";

    private static final String ADMIN_PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 创建用户后可用新密码登录() throws Exception {
        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"create-user-teacher\",\"password\":\"123456\","
                                + "\"name\":\"张老师\",\"role\":\"TEACHER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("create-user-teacher"))
                .andExpect(jsonPath("$.name").value("张老师"))
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(loginRequest("create-user-teacher", "123456"))
                .andExpect(status().isOk());
    }

    @Test
    void 创建用户时用户名重复返回409() throws Exception {
        insertAccount("dup-user", "已有用户", "TEACHER", 1);

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"dup-user\",\"password\":\"123456\","
                                + "\"name\":\"重复用户\",\"role\":\"STUDENT\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("用户名已存在"));
    }

    @Test
    void 创建用户时参数不合法返回400() throws Exception {
        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"short-pwd\",\"password\":\"123\","
                                + "\"name\":\"密码过短\",\"role\":\"TEACHER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"bad-role\",\"password\":\"123456\","
                                + "\"name\":\"角色错误\",\"role\":\"GUEST\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void 管理员重置密码后旧密码失效新密码可登录() throws Exception {
        long id = insertAccount("reset-target", "待重置教师", "TEACHER", 1);

        mockMvc.perform(post("/api/users/{id}/reset-password", id)
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"654321\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(loginRequest("reset-target", "123456"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(loginRequest("reset-target", "654321"))
                .andExpect(status().isOk());
    }

    @Test
    void 重置不存在账号的密码返回404() throws Exception {
        mockMvc.perform(post("/api/users/{id}/reset-password", 999999)
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"654321\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 教师可修改自己的密码并用新密码登录() throws Exception {
        insertAccount("self-teacher", "自助教师", "TEACHER", 1);
        String token = login("self-teacher", ADMIN_PASSWORD);

        mockMvc.perform(put("/api/me/password")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"123456\",\"newPassword\":\"abc123\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(loginRequest("self-teacher", "123456"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(loginRequest("self-teacher", "abc123"))
                .andExpect(status().isOk());
    }

    @Test
    void 学生修改密码时原密码错误返回400() throws Exception {
        insertAccount("self-student", "自助学生", "STUDENT", 1);
        String token = login("self-student", ADMIN_PASSWORD);

        mockMvc.perform(put("/api/me/password")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"wrong-password\",\"newPassword\":\"abc123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.message").value("原密码错误"));

        mockMvc.perform(loginRequest("self-student", ADMIN_PASSWORD))
                .andExpect(status().isOk());
    }

    @Test
    void 禁用账号后无法登录且旧token失效() throws Exception {
        long id = insertAccount("disabled-teacher", "待停用教师", "TEACHER", 1);
        String token = login("disabled-teacher", ADMIN_PASSWORD);

        mockMvc.perform(put("/api/users/{id}", id)
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"待停用教师\",\"role\":\"TEACHER\",\"enabled\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));

        mockMvc.perform(loginRequest("disabled-teacher", ADMIN_PASSWORD))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/me").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 软删除账号后无法登录() throws Exception {
        long id = insertAccount("deleted-student", "待删除学生", "STUDENT", 1);

        mockMvc.perform(delete("/api/users/{id}", id)
                        .header("Authorization", bearer(adminToken())))
                .andExpect(status().isOk());

        mockMvc.perform(loginRequest("deleted-student", ADMIN_PASSWORD))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/users/{id}", id)
                        .header("Authorization", bearer(adminToken())))
                .andExpect(status().isNotFound());
    }

    @Test
    void 修改用户资料返回最新数据且用户名不可改() throws Exception {
        long id = insertAccount("update-target", "旧姓名", "TEACHER", 1);

        mockMvc.perform(put("/api/users/{id}", id)
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"新姓名\",\"role\":\"STUDENT\",\"enabled\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.username").value("update-target"))
                .andExpect(jsonPath("$.name").value("新姓名"))
                .andExpect(jsonPath("$.role").value("STUDENT"));

        mockMvc.perform(put("/api/users/{id}", 999999)
                        .header("Authorization", bearer(adminToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"新姓名\",\"role\":\"STUDENT\",\"enabled\":true}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 用户列表支持关键字搜索且不返回密码() throws Exception {
        insertAccount("keyword-teacher", "关键词教师", "TEACHER", 1);

        mockMvc.perform(get("/api/users")
                        .param("page", "1")
                        .param("size", "10")
                        .param("keyword", "关键词")
                        .header("Authorization", bearer(adminToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.records[0].username").value("keyword-teacher"))
                .andExpect(jsonPath("$.records[0].passwordHash").doesNotExist());

        mockMvc.perform(get("/api/users")
                        .param("keyword", "keyword-teacher")
                        .header("Authorization", bearer(adminToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].id").exists())
                .andExpect(jsonPath("$.records[0].password").doesNotExist());
    }

    @Test
    void 非管理员访问用户管理接口返回403() throws Exception {
        insertAccount("plain-teacher", "普通教师", "TEACHER", 1);
        insertAccount("plain-student", "普通学生", "STUDENT", 1);
        String teacherToken = login("plain-teacher", ADMIN_PASSWORD);
        String studentToken = login("plain-student", ADMIN_PASSWORD);

        mockMvc.perform(get("/api/users").header("Authorization", bearer(teacherToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(teacherToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"forbidden-create\",\"password\":\"123456\","
                                + "\"name\":\"越权新增\",\"role\":\"STUDENT\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users").header("Authorization", bearer(studentToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void 未登录访问用户管理接口返回401() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"anonymous\",\"password\":\"123456\","
                                + "\"name\":\"匿名\",\"role\":\"STUDENT\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 管理员不能禁用或删除自己() throws Exception {
        Long adminId = jdbcTemplate.queryForObject(
                "select id from user_account where username = ?", Long.class, ADMIN_USERNAME);
        String token = adminToken();

        mockMvc.perform(put("/api/users/{id}", adminId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"系统管理员\",\"role\":\"ADMIN\",\"enabled\":false}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("不能禁用当前登录账号"));

        mockMvc.perform(delete("/api/users/{id}", adminId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("不能删除当前登录账号"));

        mockMvc.perform(loginRequest(ADMIN_USERNAME, ADMIN_PASSWORD))
                .andExpect(status().isOk());
    }

    private long insertAccount(String username, String displayName, String role, int enabled) {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?",
                String.class, ADMIN_USERNAME);
        jdbcTemplate.update("insert into user_account (username, password_hash, display_name, role, enabled) "
                        + "values (?, ?, ?, ?, ?)",
                username, passwordHash, displayName, role, enabled);
        return jdbcTemplate.queryForObject(
                "select id from user_account where username = ?", Long.class, username);
    }

    private String adminToken() throws Exception {
        return login(ADMIN_USERNAME, ADMIN_PASSWORD);
    }

    private String login(String username, String password) throws Exception {
        String body = mockMvc.perform(loginRequest(username, password))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder loginRequest(
            String username, String password) {
        return post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
