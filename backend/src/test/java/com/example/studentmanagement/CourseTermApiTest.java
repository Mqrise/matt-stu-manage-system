package com.example.studentmanagement;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 课程与学期管理的 API 层集成测试：覆盖增删改查、唯一键冲突 409、参数校验 400、
 * 教师与学生只读（写接口 403）以及未登录 401 与资源不存在 404。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CourseTermApiTest {

    private static final String ADMIN_USERNAME = "admin";

    private static final String TEACHER_USERNAME = "course-term-teacher";

    private static final String STUDENT_USERNAME = "course-term-student";

    private static final String PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String adminToken;

    private String teacherToken;

    private String studentToken;

    @BeforeEach
    void 准备各角色账号与凭证() throws Exception {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        insertAccount(TEACHER_USERNAME, passwordHash, "测试教师", "TEACHER");
        insertAccount(STUDENT_USERNAME, passwordHash, "测试学生", "STUDENT");
        adminToken = login(ADMIN_USERNAME);
        teacherToken = login(TEACHER_USERNAME);
        studentToken = login(STUDENT_USERNAME);
    }

    @Test
    void 课程可创建查询修改并删除() throws Exception {
        long id = createCourse("T5-CS101", "数据结构", "3.5");

        mockMvc.perform(authed(get("/api/courses/" + id), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.code").value("T5-CS101"))
                .andExpect(jsonPath("$.name").value("数据结构"))
                .andExpect(jsonPath("$.credits").isNumber());

        mockMvc.perform(authed(put("/api/courses/" + id), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseJson("T5-CS102", "数据结构与算法", "4.0")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("T5-CS102"))
                .andExpect(jsonPath("$.name").value("数据结构与算法"));

        mockMvc.perform(authed(delete("/api/courses/" + id), adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(authed(get("/api/courses/" + id), adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 课程列表支持按编号或名称模糊搜索() throws Exception {
        createCourse("T5-MATH201", "高等数学", "5.0");
        createCourse("T5-CS201", "离散数学", "3.0");

        mockMvc.perform(authed(get("/api/courses").param("keyword", "T5-MATH"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].code", hasItem("T5-MATH201")));

        mockMvc.perform(authed(get("/api/courses").param("keyword", "离散数学"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].name", hasItem("离散数学")))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void 课程编号重复返回409() throws Exception {
        createCourse("T5-DUP", "编译原理", "3.0");

        mockMvc.perform(authed(post("/api/courses"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseJson("T5-DUP", "另一门课", "2.0")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void 修改课程时编号与其他课程冲突返回409() throws Exception {
        createCourse("T5-A", "课程甲", "2.0");
        long secondId = createCourse("T5-B", "课程乙", "2.5");

        mockMvc.perform(authed(put("/api/courses/" + secondId), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseJson("T5-A", "课程乙", "2.5")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void 学分不大于0或超过20返回400() throws Exception {
        for (String credits : new String[]{"0", "-1", "20.5"}) {
            mockMvc.perform(authed(post("/api/courses"), adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(courseJson("T5-BAD", "非法学分", credits)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
        }

        mockMvc.perform(authed(post("/api/courses"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"T5-BAD\",\"name\":\"缺少学分\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void 学期可创建查询修改并删除() throws Exception {
        long id = createTerm("T5-2026 秋季学期", "2026-09-01", "2027-01-15");

        mockMvc.perform(authed(get("/api/terms/" + id), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.name").value("T5-2026 秋季学期"))
                .andExpect(jsonPath("$.startDate").value("2026-09-01"))
                .andExpect(jsonPath("$.endDate").value("2027-01-15"));

        mockMvc.perform(authed(put("/api/terms/" + id), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(termJson("T5-2026 秋季学期", "2026-09-05", "2027-01-20")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate").value("2026-09-05"))
                .andExpect(jsonPath("$.endDate").value("2027-01-20"));

        mockMvc.perform(authed(delete("/api/terms/" + id), adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(authed(get("/api/terms/" + id), adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 学期列表支持按名称模糊搜索() throws Exception {
        createTerm("T5-2026 春季学期", "2026-02-20", "2026-07-10");

        mockMvc.perform(authed(get("/api/terms").param("keyword", "T5-2026 春季").param("size", "5"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].name", hasItem("T5-2026 春季学期")))
                .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void 学期名称重复返回409() throws Exception {
        createTerm("T5-重复学期", "2026-09-01", "2027-01-15");

        mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(termJson("T5-重复学期", "2027-02-20", "2027-07-10")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void 学期开始日期不早于结束日期返回400() throws Exception {
        mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(termJson("T5-日期颠倒", "2026-09-02", "2026-09-01")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(termJson("T5-日期相同", "2026-09-01", "2026-09-01")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"T5-缺少日期\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void 教师与学生可以读取课程与学期列表() throws Exception {
        long courseId = createCourse("T5-READ", "只读课程", "2.0");
        long termId = createTerm("T5-只读学期", "2026-09-01", "2027-01-15");

        for (String token : new String[]{teacherToken, studentToken}) {
            mockMvc.perform(authed(get("/api/courses"), token))
                    .andExpect(status().isOk());
            mockMvc.perform(authed(get("/api/courses/" + courseId), token))
                    .andExpect(status().isOk());
            mockMvc.perform(authed(get("/api/terms"), token))
                    .andExpect(status().isOk());
            mockMvc.perform(authed(get("/api/terms/" + termId), token))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void 教师与学生调用课程写接口返回403() throws Exception {
        long courseId = createCourse("T5-WRITE", "越权课程", "2.0");

        for (String token : new String[]{teacherToken, studentToken}) {
            mockMvc.perform(authed(post("/api/courses"), token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(courseJson("T5-WRITE-NEW", "越权新增", "2.0")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            mockMvc.perform(authed(put("/api/courses/" + courseId), token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(courseJson("T5-WRITE-NEW", "越权修改", "2.0")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            mockMvc.perform(authed(delete("/api/courses/" + courseId), token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    @Test
    void 教师与学生调用学期写接口返回403() throws Exception {
        long termId = createTerm("T5-越权学期", "2026-09-01", "2027-01-15");

        for (String token : new String[]{teacherToken, studentToken}) {
            mockMvc.perform(authed(post("/api/terms"), token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(termJson("T5-越权新学期", "2027-02-20", "2027-07-10")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            mockMvc.perform(authed(put("/api/terms/" + termId), token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(termJson("T5-越权学期", "2026-09-05", "2027-01-20")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            mockMvc.perform(authed(delete("/api/terms/" + termId), token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    @Test
    void 未登录访问课程与学期返回401() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        mockMvc.perform(get("/api/terms"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseJson("T5-ANON", "匿名课程", "2.0")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void 不存在的课程或学期返回404() throws Exception {
        mockMvc.perform(authed(get("/api/courses/999999"), adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mockMvc.perform(authed(put("/api/courses/999999"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseJson("T5-NONE", "不存在", "2.0")))
                .andExpect(status().isNotFound());

        mockMvc.perform(authed(delete("/api/courses/999999"), adminToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(authed(get("/api/terms/999999"), adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mockMvc.perform(authed(delete("/api/terms/999999"), adminToken))
                .andExpect(status().isNotFound());
    }

    private void insertAccount(String username, String passwordHash, String displayName, String role) {
        jdbcTemplate.update("insert into user_account (username, password_hash, display_name, role, enabled) "
                + "values (?, ?, ?, ?, 1)", username, passwordHash, displayName, role);
    }

    private String login(String username) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private MockHttpServletRequestBuilder authed(MockHttpServletRequestBuilder builder, String token) {
        return builder.header("Authorization", "Bearer " + token);
    }

    private String courseJson(String code, String name, String credits) {
        return "{\"code\":\"" + code + "\",\"name\":\"" + name + "\",\"credits\":" + credits + "}";
    }

    private String termJson(String name, String startDate, String endDate) {
        return "{\"name\":\"" + name + "\",\"startDate\":\"" + startDate + "\",\"endDate\":\"" + endDate + "\"}";
    }

    private long createCourse(String code, String name, String credits) throws Exception {
        String body = mockMvc.perform(authed(post("/api/courses"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseJson(code, name, credits)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createTerm(String name, String startDate, String endDate) throws Exception {
        String body = mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(termJson(name, startDate, endDate)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
