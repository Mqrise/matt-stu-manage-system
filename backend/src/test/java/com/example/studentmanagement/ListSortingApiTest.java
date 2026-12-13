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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 列表排序白名单的 API 层集成测试：合法字段与方向生效（学生、课程、用户），
 * 非法字段与非法方向返回 400，缺省仍按 id 升序。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ListSortingApiTest {

    private static final String ADMIN_USERNAME = "admin";

    private static final String PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String adminToken;

    @BeforeEach
    void 准备管理员凭证() throws Exception {
        adminToken = login(ADMIN_USERNAME);
    }

    @Test
    void 学生列表可按白名单字段升降序排序() throws Exception {
        long classId = createClass("T11 排序班");
        createStudent("2026001", "排序甲", classId);
        createStudent("2026002", "排序乙", classId);
        createStudent("2026003", "排序丙", classId);

        mockMvc.perform(authed(get("/api/students")
                        .param("classId", String.valueOf(classId))
                        .param("sort", "studentNo")
                        .param("order", "desc"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].studentNo").value("2026003"))
                .andExpect(jsonPath("$.records[2].studentNo").value("2026001"));

        mockMvc.perform(authed(get("/api/students")
                        .param("classId", String.valueOf(classId))
                        .param("sort", "studentNo")
                        .param("order", "asc"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].studentNo").value("2026001"));

        // 只给 sort 时默认升序
        mockMvc.perform(authed(get("/api/students")
                        .param("classId", String.valueOf(classId))
                        .param("sort", "studentNo"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].studentNo").value("2026001"));
    }

    @Test
    void 课程学期与用户列表可按白名单字段排序() throws Exception {
        createCourse("T11-S1", "排序课程一");
        createCourse("T11-S2", "排序课程二");
        createCourse("T11-S3", "排序课程三");
        mockMvc.perform(authed(get("/api/courses")
                        .param("keyword", "T11-S")
                        .param("sort", "code")
                        .param("order", "desc"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].code").value("T11-S3"));

        createTerm("T11 排序学期", "2026-09-01", "2027-01-15");
        createTerm("T11 排序学期二", "2027-02-20", "2027-07-10");
        mockMvc.perform(authed(get("/api/terms")
                        .param("keyword", "T11 排序学期")
                        .param("sort", "startDate")
                        .param("order", "desc"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].name").value("T11 排序学期二"));

        insertAccount("sort-user-a");
        insertAccount("sort-user-b");
        mockMvc.perform(authed(get("/api/users")
                        .param("keyword", "sort-user")
                        .param("sort", "username")
                        .param("order", "desc"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].username").value("sort-user-b"));
    }

    @Test
    void 非法排序字段或方向返回400() throws Exception {
        mockMvc.perform(authed(get("/api/students").param("sort", "password"), adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(authed(get("/api/courses").param("sort", "code").param("order", "up"), adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(authed(get("/api/users").param("sort", "passwordHash"), adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(authed(get("/api/classes").param("sort", "name").param("order", "desc"), adminToken))
                .andExpect(status().isOk());
    }

    private String login(String username) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private long createClass(String name) throws Exception {
        String body = mockMvc.perform(authed(post("/api/classes"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private void createStudent(String studentNo, String name, long classId) throws Exception {
        mockMvc.perform(authed(post("/api/students"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + studentNo + "\",\"name\":\"" + name
                                + "\",\"gender\":\"MALE\",\"classId\":" + classId + ",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isCreated());
    }

    private void createCourse(String code, String name) throws Exception {
        mockMvc.perform(authed(post("/api/courses"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\",\"name\":\"" + name + "\",\"credits\":2.0}"))
                .andExpect(status().isCreated());
    }

    private void createTerm(String name, String startDate, String endDate) throws Exception {
        mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"startDate\":\"" + startDate
                                + "\",\"endDate\":\"" + endDate + "\"}"))
                .andExpect(status().isCreated());
    }

    private void insertAccount(String username) {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        jdbcTemplate.update("insert into user_account (username, password_hash, display_name, role, enabled) "
                + "values (?, ?, ?, 'TEACHER', 1)", username, passwordHash, username);
    }

    private MockHttpServletRequestBuilder authed(MockHttpServletRequestBuilder builder, String token) {
        return builder.header("Authorization", "Bearer " + token);
    }
}
