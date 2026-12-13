package com.example.studentmanagement;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 学生档案与登录账号绑定的 API 层集成测试：覆盖绑定学生账号、绑定非法账号的错误语义
 * （不存在 404、角色不符 400、重复绑定 409）、解绑，以及用户列表的 unbound 筛选与 boundStudent 标记。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentAccountBindingApiTest {

    private static final String ADMIN_USERNAME = "admin";

    private static final String PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 创建学生时可绑定学生账号并返回账号用户名() throws Exception {
        String token = login(ADMIN_USERNAME);
        Long classId = createClass(token, "绑定 2401");
        Long accountId = insertAccount("bind-create-student", "待绑定学生", "STUDENT", 0);

        String body = mockMvc.perform(createStudentRequest(token,
                        studentBody("BIND-001", "待绑定学生", classId, "\"userAccountId\":" + accountId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userAccountId").value(accountId))
                .andExpect(jsonPath("$.accountUsername").value("bind-create-student"))
                .andReturn().getResponse().getContentAsString();
        Long studentId = idOf(body);

        mockMvc.perform(get("/api/students/{id}", studentId).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userAccountId").value(accountId))
                .andExpect(jsonPath("$.accountUsername").value("bind-create-student"));
    }

    @Test
    void 绑定不存在的账号返回404() throws Exception {
        String token = login(ADMIN_USERNAME);
        Long classId = createClass(token, "绑定 2402");

        mockMvc.perform(createStudentRequest(token,
                        studentBody("BIND-002", "账号不存在", classId, "\"userAccountId\":999999")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 绑定已软删除的账号返回404() throws Exception {
        String token = login(ADMIN_USERNAME);
        Long classId = createClass(token, "绑定 2403");
        Long accountId = insertAccount("bind-deleted-student", "已删除学生", "STUDENT", 1);

        mockMvc.perform(createStudentRequest(token,
                        studentBody("BIND-003", "账号已删除", classId, "\"userAccountId\":" + accountId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 绑定非学生角色的账号返回400() throws Exception {
        String token = login(ADMIN_USERNAME);
        Long classId = createClass(token, "绑定 2404");
        Long teacherId = insertAccount("bind-teacher", "教师账号", "TEACHER", 0);

        mockMvc.perform(createStudentRequest(token,
                        studentBody("BIND-004", "绑定教师", classId, "\"userAccountId\":" + teacherId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void 账号已绑定其他学生档案时新增与修改均返回409() throws Exception {
        String token = login(ADMIN_USERNAME);
        Long classId = createClass(token, "绑定 2405");
        Long accountId = insertAccount("bind-taken-student", "已被绑定", "STUDENT", 0);
        createStudent(token, studentBody("BIND-005", "先绑定者", classId, "\"userAccountId\":" + accountId));

        mockMvc.perform(createStudentRequest(token,
                        studentBody("BIND-006", "后绑定者", classId, "\"userAccountId\":" + accountId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        Long otherStudentId = createStudent(token, studentBody("BIND-007", "抢绑定", classId, null));
        mockMvc.perform(put("/api/students/{id}", otherStudentId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("BIND-007", "抢绑定", classId, "\"userAccountId\":" + accountId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void 更新时可用null解绑并保留原账号可用() throws Exception {
        String token = login(ADMIN_USERNAME);
        Long classId = createClass(token, "绑定 2406");
        Long accountId = insertAccount("bind-clear-student", "待解绑学生", "STUDENT", 0);
        Long studentId = createStudent(token,
                studentBody("BIND-008", "待解绑", classId, "\"userAccountId\":" + accountId));

        mockMvc.perform(put("/api/students/{id}", studentId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("BIND-008", "待解绑", classId, "\"userAccountId\":null")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userAccountId").doesNotExist())
                .andExpect(jsonPath("$.accountUsername").doesNotExist());

        // 解绑后该账号重新出现在「未绑定学生账号」里
        mockMvc.perform(get("/api/users").param("role", "STUDENT").param("unbound", "true")
                        .param("keyword", "bind-clear-student").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.records[0].username").value("bind-clear-student"));
    }

    @Test
    void 用户列表支持未绑定筛选并标记绑定状态() throws Exception {
        String token = login(ADMIN_USERNAME);
        Long classId = createClass(token, "绑定 2407");
        Long boundAccountId = insertAccount("bind-filter-bound", "已绑定账号", "STUDENT", 0);
        insertAccount("bind-filter-free", "未绑定账号", "STUDENT", 0);
        insertAccount("bind-filter-teacher", "教师账号", "TEACHER", 0);
        Long studentId = createStudent(token,
                studentBody("BIND-009", "已绑定学生", classId, "\"userAccountId\":" + boundAccountId));

        mockMvc.perform(get("/api/users").param("role", "STUDENT").param("unbound", "true")
                        .param("keyword", "bind-filter").param("size", "100")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.records[*].username", containsInAnyOrder("bind-filter-free")))
                .andExpect(jsonPath("$.records[0].boundStudent").value(false));

        mockMvc.perform(get("/api/users").param("role", "STUDENT")
                        .param("keyword", "bind-filter").param("size", "100")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));

        mockMvc.perform(get("/api/users").param("keyword", "bind-filter-bound")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].boundStudent").value(true));

        mockMvc.perform(get("/api/users").param("keyword", "bind-filter-teacher")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].boundStudent").value(false));

        // 档案软删除后，账号重新成为未绑定
        mockMvc.perform(delete("/api/students/{id}", studentId).header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/users").param("role", "STUDENT").param("unbound", "true")
                        .param("keyword", "bind-filter").param("size", "100")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));
    }

    @Test
    void 学生列表返回关联账号用户名() throws Exception {
        String token = login(ADMIN_USERNAME);
        Long classId = createClass(token, "绑定 2408");
        Long accountId = insertAccount("bind-list-student", "列表学生", "STUDENT", 0);
        createStudent(token, studentBody("BIND-010", "有账号", classId, "\"userAccountId\":" + accountId));
        createStudent(token, studentBody("BIND-011", "无账号", classId, "\"autoCreateAccount\":false"));

        mockMvc.perform(get("/api/students").param("classId", String.valueOf(classId))
                        .param("size", "100").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.records[*].studentNo", containsInAnyOrder("BIND-010", "BIND-011")))
                .andExpect(jsonPath("$.records[0].accountUsername").value("bind-list-student"))
                .andExpect(jsonPath("$.records[1].accountUsername").doesNotExist());
    }

    private String login(String username) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private Long createClass(String token, String name) throws Exception {
        String body = mockMvc.perform(post("/api/classes")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idOf(body);
    }

    private MockHttpServletRequestBuilder createStudentRequest(String token, String body) {
        return post("/api/students")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }

    private Long createStudent(String token, String body) throws Exception {
        String created = mockMvc.perform(createStudentRequest(token, body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idOf(created);
    }

    private String studentBody(String studentNo, String name, Long classId, String extraFields) {
        StringBuilder body = new StringBuilder("{\"studentNo\":\"")
                .append(studentNo)
                .append("\",\"name\":\"")
                .append(name)
                .append("\",\"gender\":\"MALE\",\"classId\":")
                .append(classId)
                .append(",\"status\":\"ACTIVE\"");
        if (extraFields != null && !extraFields.isBlank()) {
            body.append(',').append(extraFields);
        }
        return body.append('}').toString();
    }

    private Long insertAccount(String username, String displayName, String role, int deleted) {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        jdbcTemplate.update("insert into user_account (username, password_hash, display_name, role, enabled, deleted) "
                        + "values (?, ?, ?, ?, 1, ?)",
                username, passwordHash, displayName, role, deleted);
        return jdbcTemplate.queryForObject("select id from user_account where username = ?", Long.class, username);
    }

    private Long idOf(String json) {
        return Long.valueOf(JsonPath.read(json, "$.id").toString());
    }
}
