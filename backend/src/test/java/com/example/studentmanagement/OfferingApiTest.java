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

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 开课管理的 API 层集成测试：覆盖管理员增删改查、课程+学期+教师唯一 409、容量非法 400、
 * 引用不存在 404、教师越权写 403、教师只看自己的开课以及未登录 401。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OfferingApiTest {

    private static final String ADMIN_USERNAME = "admin";

    private static final String PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String adminToken;

    private String teacherToken;

    private String otherTeacherToken;

    private String studentToken;

    private long teacherId;

    private long otherTeacherId;

    @BeforeEach
    void 准备各角色账号与凭证() throws Exception {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        teacherId = insertAccount("offering-teacher", passwordHash, "开课教师", "TEACHER");
        otherTeacherId = insertAccount("offering-teacher-2", passwordHash, "另一位教师", "TEACHER");
        insertAccount("offering-student", passwordHash, "开课学生", "STUDENT");
        adminToken = login(ADMIN_USERNAME);
        teacherToken = login("offering-teacher");
        otherTeacherToken = login("offering-teacher-2");
        studentToken = login("offering-student");
    }

    @Test
    void 开课可创建查询修改并删除() throws Exception {
        long courseId = createCourse("T6-CS101", "数据结构", "3.5");
        long termId = createTerm("T6-2026 秋季学期", "2026-09-01", "2027-01-15");

        long id = createOffering(courseId, termId, teacherId, 40);

        mockMvc.perform(authed(get("/api/offerings/" + id), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.courseId").value((int) courseId))
                .andExpect(jsonPath("$.courseCode").value("T6-CS101"))
                .andExpect(jsonPath("$.courseName").value("数据结构"))
                .andExpect(jsonPath("$.termId").value((int) termId))
                .andExpect(jsonPath("$.termName").value("T6-2026 秋季学期"))
                .andExpect(jsonPath("$.teacherId").value((int) teacherId))
                .andExpect(jsonPath("$.teacherName").value("开课教师"))
                .andExpect(jsonPath("$.capacity").value(40))
                .andExpect(jsonPath("$.enrolled").value(0))
                .andExpect(jsonPath("$.full").value(false));

        mockMvc.perform(authed(put("/api/offerings/" + id), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offeringJson(courseId, termId, otherTeacherId, 60)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherId").value((int) otherTeacherId))
                .andExpect(jsonPath("$.teacherName").value("另一位教师"))
                .andExpect(jsonPath("$.capacity").value(60));

        mockMvc.perform(authed(delete("/api/offerings/" + id), adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(authed(get("/api/offerings/" + id), adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 开课列表支持按课程学期教师筛选() throws Exception {
        long courseId = createCourse("T6-MATH201", "高等数学", "5.0");
        long otherCourseId = createCourse("T6-CS201", "离散数学", "3.0");
        long termId = createTerm("T6-2027 春季学期", "2027-02-20", "2027-07-10");

        long targetId = createOffering(courseId, termId, teacherId, 30);
        createOffering(otherCourseId, termId, otherTeacherId, 30);

        mockMvc.perform(authed(get("/api/offerings").param("courseId", String.valueOf(courseId)), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].id", hasItem((int) targetId)))
                .andExpect(jsonPath("$.records", hasSize(1)));

        mockMvc.perform(authed(get("/api/offerings")
                        .param("termId", String.valueOf(termId))
                        .param("teacherId", String.valueOf(otherTeacherId)), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].teacherId", everyItem(is((int) otherTeacherId))));

        mockMvc.perform(authed(get("/api/offerings").param("size", "5"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void 同一课程学期教师重复开课返回409() throws Exception {
        long courseId = createCourse("T6-DUP", "编译原理", "3.0");
        long termId = createTerm("T6-重复学期", "2026-09-01", "2027-01-15");
        createOffering(courseId, termId, teacherId, 30);

        mockMvc.perform(authed(post("/api/offerings"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offeringJson(courseId, termId, teacherId, 50)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        long otherId = createOffering(courseId, termId, otherTeacherId, 30);
        mockMvc.perform(authed(put("/api/offerings/" + otherId), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offeringJson(courseId, termId, teacherId, 30)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void 容量不大于0或缺失返回400() throws Exception {
        long courseId = createCourse("T6-BAD", "非法容量课程", "2.0");
        long termId = createTerm("T6-非法容量学期", "2026-09-01", "2027-01-15");

        for (int capacity : new int[]{0, -1}) {
            mockMvc.perform(authed(post("/api/offerings"), adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(offeringJson(courseId, termId, teacherId, capacity)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
        }

        mockMvc.perform(authed(post("/api/offerings"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + ",\"termId\":" + termId
                                + ",\"teacherId\":" + teacherId + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void 引用不存在的课程学期或教师返回404() throws Exception {
        long courseId = createCourse("T6-REF", "引用课程", "2.0");
        long termId = createTerm("T6-引用学期", "2026-09-01", "2027-01-15");

        mockMvc.perform(authed(post("/api/offerings"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offeringJson(999999, termId, teacherId, 30)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mockMvc.perform(authed(post("/api/offerings"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offeringJson(courseId, 999999, teacherId, 30)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mockMvc.perform(authed(post("/api/offerings"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offeringJson(courseId, termId, 999999, 30)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 教师与学生调用开课写接口返回403() throws Exception {
        long courseId = createCourse("T6-WRITE", "越权开课", "2.0");
        long termId = createTerm("T6-越权学期", "2026-09-01", "2027-01-15");
        long id = createOffering(courseId, termId, teacherId, 30);

        for (String token : new String[]{teacherToken, studentToken}) {
            mockMvc.perform(authed(post("/api/offerings"), token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(offeringJson(courseId, termId, otherTeacherId, 30)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            mockMvc.perform(authed(put("/api/offerings/" + id), token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(offeringJson(courseId, termId, teacherId, 50)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            mockMvc.perform(authed(delete("/api/offerings/" + id), token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    @Test
    void 教师只能看到自己的开课() throws Exception {
        long courseId = createCourse("T6-MINE", "我的开课", "2.0");
        long termId = createTerm("T6-我的学期", "2026-09-01", "2027-01-15");
        long mineId = createOffering(courseId, termId, teacherId, 30);

        mockMvc.perform(authed(get("/api/offerings"), teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].teacherId", everyItem(is((int) teacherId))))
                .andExpect(jsonPath("$.records[*].id", hasItem((int) mineId)));

        mockMvc.perform(authed(get("/api/offerings").param("teacherId", String.valueOf(otherTeacherId)),
                        teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].teacherId", everyItem(is((int) teacherId))));

        mockMvc.perform(authed(get("/api/offerings/" + mineId), teacherToken))
                .andExpect(status().isOk());

        mockMvc.perform(authed(get("/api/offerings/" + mineId), otherTeacherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void 学生可以读取全部开课列表与详情() throws Exception {
        long courseId = createCourse("T6-READ", "只读开课", "2.0");
        long termId = createTerm("T6-只读学期", "2026-09-01", "2027-01-15");
        long id = createOffering(courseId, termId, teacherId, 30);

        mockMvc.perform(authed(get("/api/offerings").param("courseId", String.valueOf(courseId)), studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].id", hasItem((int) id)))
                .andExpect(jsonPath("$.records", hasSize(1)));

        mockMvc.perform(authed(get("/api/offerings/" + id), studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseCode").value("T6-READ"));
    }

    @Test
    void 未登录访问开课接口返回401() throws Exception {
        mockMvc.perform(get("/api/offerings"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        mockMvc.perform(post("/api/offerings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offeringJson(1, 1, 1, 30)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void 管理员可以按角色筛选用户账号() throws Exception {
        mockMvc.perform(authed(get("/api/users")
                        .param("role", "TEACHER")
                        .param("keyword", "offering-teacher"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].role", everyItem(is("TEACHER"))))
                .andExpect(jsonPath("$.records[*].username", hasItem("offering-teacher")));
    }

    private long insertAccount(String username, String passwordHash, String displayName, String role) {
        jdbcTemplate.update("insert into user_account (username, password_hash, display_name, role, enabled) "
                + "values (?, ?, ?, ?, 1)", username, passwordHash, displayName, role);
        return jdbcTemplate.queryForObject(
                "select id from user_account where username = ?", Long.class, username);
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

    private String offeringJson(long courseId, long termId, long teacherId, int capacity) {
        return "{\"courseId\":" + courseId + ",\"termId\":" + termId
                + ",\"teacherId\":" + teacherId + ",\"capacity\":" + capacity + "}";
    }

    private long createCourse(String code, String name, String credits) throws Exception {
        String body = mockMvc.perform(authed(post("/api/courses"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\",\"name\":\"" + name + "\",\"credits\":" + credits + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createTerm(String name, String startDate, String endDate) throws Exception {
        String body = mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"startDate\":\"" + startDate
                                + "\",\"endDate\":\"" + endDate + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createOffering(long courseId, long termId, long teacherId, int capacity) throws Exception {
        String body = mockMvc.perform(authed(post("/api/offerings"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offeringJson(courseId, termId, teacherId, capacity)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
