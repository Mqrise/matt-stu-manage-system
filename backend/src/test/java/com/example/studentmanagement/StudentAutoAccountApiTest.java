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
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 「建档即开号」的 API 层集成测试：新增学生缺省自动创建并绑定登录账号（用户名=学号），
 * 可显式关闭；显式传 userAccountId 时按既有逻辑绑定；用户名与学号重复返回 409；
 * 账号插入失败时学生档案与学生账号一并回滚。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentAutoAccountApiTest {

    private static final String ADMIN_USERNAME = "admin";

    private static final String PASSWORD = "123456";

    /** `app.student.default-password` 的文档默认值，作为独立于实现的期望来源。 */
    private static final String DEFAULT_STUDENT_PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 新增学生缺省自动创建并绑定登录账号() throws Exception {
        String token = login(ADMIN_USERNAME, PASSWORD);
        Long classId = createClass(token, "开号 2501");

        String body = mockMvc.perform(createStudentRequest(token,
                        studentBody("AUTO-2501-001", "自动开号", classId, null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentNo").value("AUTO-2501-001"))
                .andExpect(jsonPath("$.userAccountId").isNumber())
                .andExpect(jsonPath("$.accountUsername").value("AUTO-2501-001"))
                .andExpect(jsonPath("$.initialPassword").value(DEFAULT_STUDENT_PASSWORD))
                .andReturn().getResponse().getContentAsString();
        Long studentId = idOf(body);

        mockMvc.perform(get("/api/students/{id}", studentId).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountUsername").value("AUTO-2501-001"));

        // 自动创建的账号可登录，角色为学生，显示名取自学生姓名
        String studentToken = login("AUTO-2501-001", DEFAULT_STUDENT_PASSWORD);
        mockMvc.perform(get("/api/me").header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("AUTO-2501-001"))
                .andExpect(jsonPath("$.name").value("自动开号"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void 显式关闭自动开号时不建账号也不返回初始密码() throws Exception {
        String token = login(ADMIN_USERNAME, PASSWORD);
        Long classId = createClass(token, "开号 2502");

        String body = mockMvc.perform(createStudentRequest(token,
                        studentBody("AUTO-2502-001", "不开号", classId, "\"autoCreateAccount\":false")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userAccountId").doesNotExist())
                .andExpect(jsonPath("$.accountUsername").doesNotExist())
                .andExpect(jsonPath("$.initialPassword").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        Long studentId = idOf(body);

        mockMvc.perform(get("/api/students/{id}", studentId).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userAccountId").doesNotExist());

        Integer accounts = jdbcTemplate.queryForObject(
                "select count(*) from user_account where username = ?", Integer.class, "AUTO-2502-001");
        assertThat(accounts).isZero();
    }

    @Test
    void 显式传账号时按既有逻辑绑定且不再自动建号() throws Exception {
        String token = login(ADMIN_USERNAME, PASSWORD);
        Long classId = createClass(token, "开号 2503");
        Long accountId = insertAccount("auto-bind-existing", "待绑定学生", "STUDENT", 0);

        mockMvc.perform(createStudentRequest(token,
                        studentBody("AUTO-2503-001", "待绑定学生", classId, "\"userAccountId\":" + accountId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userAccountId").value(accountId))
                .andExpect(jsonPath("$.accountUsername").value("auto-bind-existing"))
                .andExpect(jsonPath("$.initialPassword").doesNotExist());

        Integer accounts = jdbcTemplate.queryForObject(
                "select count(*) from user_account where username = ?", Integer.class, "AUTO-2503-001");
        assertThat(accounts).isZero();
    }

    @Test
    void 学号与已有登录账号同名时返回409并提示() throws Exception {
        String token = login(ADMIN_USERNAME, PASSWORD);
        Long classId = createClass(token, "开号 2504");
        insertAccount("AUTO-2504-001", "已占用账号", "STUDENT", 0);

        mockMvc.perform(createStudentRequest(token,
                        studentBody("AUTO-2504-001", "撞名学生", classId, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("登录账号已存在，用户名与学号相同"));

        mockMvc.perform(get("/api/students").param("keyword", "AUTO-2504-001")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void 自动开号失败时学生档案与账号一并回滚() throws Exception {
        String token = login(ADMIN_USERNAME, PASSWORD);
        // 本用例不参与测试事务，才能观察到服务层事务的真实回滚；因此自建数据在 finally 里物理清理。
        Long classId = createClass(token, "开号 2505");
        try {
            // 唯一键覆盖软删除行：这条历史档案会让本次插入在数据库层冲突，
            // 而应用层「学号已存在」校验（只看未删除行）放行，从而覆盖「账号已插入、事务回滚」的路径。
            jdbcTemplate.update("insert into student (student_no, name, gender, class_id, status, deleted) "
                            + "values (?, ?, 'MALE', ?, 'ACTIVE', 1)",
                    "AUTO-2505-001", "历史档案", classId);

            mockMvc.perform(createStudentRequest(token,
                            studentBody("AUTO-2505-001", "回滚学生", classId, null)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("CONFLICT"));

            Integer accounts = jdbcTemplate.queryForObject(
                    "select count(*) from user_account where username = ?", Integer.class, "AUTO-2505-001");
            assertThat(accounts).isZero();

            Integer students = jdbcTemplate.queryForObject(
                    "select count(*) from student where student_no = ? and deleted = 0",
                    Integer.class, "AUTO-2505-001");
            assertThat(students).isZero();
        } finally {
            jdbcTemplate.update("delete from student where student_no = ?", "AUTO-2505-001");
            jdbcTemplate.update("delete from user_account where username = ?", "AUTO-2505-001");
            jdbcTemplate.update("delete from classroom where id = ?", classId);
        }
    }

    private String login(String username, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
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
