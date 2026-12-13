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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 成绩录入与查看的 API 层集成测试：覆盖教师批量录入与覆盖修改、0 与 100 边界、
 * 非法值 400、越权 403、未选课学生 404、已有成绩退课 409，以及学生自查的数据范围与待录入 null。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GradeApiTest {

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

    private String otherStudentToken;

    private long teacherId;

    private long studentId;

    private long otherStudentId;

    private long classId;

    private long termId;

    @BeforeEach
    void 准备账号档案与凭证() throws Exception {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        teacherId = insertAccount("grade-teacher", passwordHash, "成绩教师", "TEACHER");
        insertAccount("grade-teacher-2", passwordHash, "无关教师", "TEACHER");
        long studentAccountId = insertAccount("grade-student", passwordHash, "成绩学生", "STUDENT");
        long otherStudentAccountId = insertAccount("grade-student-2", passwordHash, "另一学生", "STUDENT");

        adminToken = login(ADMIN_USERNAME);
        teacherToken = login("grade-teacher");
        otherTeacherToken = login("grade-teacher-2");
        studentToken = login("grade-student");
        otherStudentToken = login("grade-student-2");

        classId = createClass("T8 成绩班");
        studentId = createStudent("T8-S001", "成绩学生", studentAccountId);
        otherStudentId = createStudent("T8-S002", "另一学生", otherStudentAccountId);
        termId = createTerm("T8 成绩学期", LocalDate.now().minusDays(10), LocalDate.now().plusDays(80));
    }

    @Test
    void 教师批量录入成绩后开课成绩与学生自查同步() throws Exception {
        long offeringId = createOffering("T8-CS101", "数据库原理", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");
        enroll(offeringId, otherStudentToken, otherStudentId, "T8-S002");

        submitGrades(offeringId, teacherToken, "[" + grade(studentId, "0") + "," + grade(otherStudentId, "100") + "]")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        String roster = mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), adminToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(scoreOf(roster, studentId)).isEqualTo(0);
        assertThat(scoreOf(roster, otherStudentId)).isEqualTo(100);

        String mine = mockMvc.perform(authed(get("/api/me/grades"), studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Map<String, Object> item = itemOfOffering(mine, offeringId);
        assertThat(item.get("score")).isEqualTo(0);
        assertThat(item.get("courseCode")).isEqualTo("T8-CS101");
        assertThat(item.get("courseName")).isEqualTo("数据库原理");
        assertThat(item.get("termName")).isEqualTo("T8 成绩学期");
        assertThat(item.get("teacherName")).isEqualTo("成绩教师");
        assertThat(((Number) item.get("credits")).doubleValue()).isEqualTo(3.0);
    }

    @Test
    void 成绩越界或非整数返回400且不写入() throws Exception {
        long offeringId = createOffering("T8-CS102", "操作系统", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");

        for (String invalid : new String[]{"-1", "101", "85.5", "\"abc\""}) {
            submitGrades(offeringId, teacherToken, "[" + grade(studentId, invalid) + "]")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
        }

        String roster = mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), teacherToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(scoreOf(roster, studentId)).isNull();
    }

    @Test
    void 覆盖修改成绩生效且不保留历史() throws Exception {
        long offeringId = createOffering("T8-CS103", "计算机网络", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");

        submitGrades(offeringId, teacherToken, "[" + grade(studentId, "60") + "]")
                .andExpect(status().isOk());
        submitGrades(offeringId, teacherToken, "[" + grade(studentId, "95") + "]")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].score").value(95));

        String roster = mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(scoreOf(roster, studentId)).isEqualTo(95);

        String mine = mockMvc.perform(authed(get("/api/me/grades"), studentToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(itemOfOffering(mine, offeringId).get("score")).isEqualTo(95);
    }

    @Test
    void 教师不能录入他人开课的成绩() throws Exception {
        long offeringId = createOffering("T8-CS104", "编译原理", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");

        submitGrades(offeringId, otherTeacherToken, "[" + grade(studentId, "80") + "]")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(authed(put("/api/offerings/999999/grades"), teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gradesBody("[" + grade(studentId, "80") + "]")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 管理员与学生不能录入成绩() throws Exception {
        long offeringId = createOffering("T8-CS105", "软件工程", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");

        for (String token : new String[]{adminToken, studentToken}) {
            submitGrades(offeringId, token, "[" + grade(studentId, "80") + "]")
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    @Test
    void 给未选该开课的学生录成绩返回404() throws Exception {
        long offeringId = createOffering("T8-CS106", "算法设计", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");

        submitGrades(offeringId, teacherToken, "[" + grade(otherStudentId, "80") + "]")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        submitGrades(offeringId, teacherToken, "[" + grade(999999L, "80") + "]")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 已有成绩的选课不能退课而待录入的可以退课() throws Exception {
        long offeringId = createOffering("T8-CS107", "信息安全", 5);
        long gradedEnrollmentId = enroll(offeringId, studentToken, studentId, "T8-S001");
        long pendingEnrollmentId = enroll(offeringId, otherStudentToken, otherStudentId, "T8-S002");
        submitGrades(offeringId, teacherToken, "[" + grade(studentId, "70") + "]")
                .andExpect(status().isOk());

        mockMvc.perform(authed(delete("/api/enrollments/" + gradedEnrollmentId), studentToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        mockMvc.perform(authed(delete("/api/enrollments/" + pendingEnrollmentId), otherStudentToken))
                .andExpect(status().isOk());

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void 管理员可读全部成绩教师只读本人开课学生403() throws Exception {
        long offeringId = createOffering("T8-CS108", "分布式系统", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");
        submitGrades(offeringId, teacherToken, "[" + grade(studentId, "88") + "]")
                .andExpect(status().isOk());

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentNo").value("T8-S001"))
                .andExpect(jsonPath("$[0].studentName").value("成绩学生"));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), otherTeacherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(authed(get("/api/offerings/999999/grades"), adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 学生只能看到自己的成绩且待录入为null() throws Exception {
        long offeringId = createOffering("T8-CS109", "人工智能", 5);
        long pendingOfferingId = createOffering("T8-CS110", "机器学习", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");
        enroll(pendingOfferingId, studentToken, studentId, "T8-S001");
        enroll(offeringId, otherStudentToken, otherStudentId, "T8-S002");
        submitGrades(offeringId, teacherToken,
                "[" + grade(studentId, "76") + "," + grade(otherStudentId, "59") + "]")
                .andExpect(status().isOk());

        String mine = mockMvc.perform(authed(get("/api/me/grades"), studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(itemOfOffering(mine, offeringId).get("score")).isEqualTo(76);
        assertThat(itemOfOffering(mine, pendingOfferingId)).containsKey("score");
        assertThat(itemOfOffering(mine, pendingOfferingId).get("score")).isNull();

        String otherMine = mockMvc.perform(authed(get("/api/me/grades"), otherStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(itemOfOffering(otherMine, offeringId).get("score")).isEqualTo(59);
    }

    @Test
    void 管理员与教师不能读取我的成绩() throws Exception {
        for (String token : new String[]{adminToken, teacherToken, otherTeacherToken}) {
            mockMvc.perform(authed(get("/api/me/grades"), token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    @Test
    void 批量提交含未选课学生时整批不落库() throws Exception {
        long offeringId = createOffering("T8-CS111", "编译技术", 5);
        enroll(offeringId, studentToken, studentId, "T8-S001");

        submitGrades(offeringId, teacherToken,
                "[" + grade(studentId, "60") + "," + grade(otherStudentId, "70") + "]")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        String roster = mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/grades"), teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(scoreOf(roster, studentId)).isNull();
    }

    @Test
    void 学生详情回填选课与成绩且待录入为null() throws Exception {
        long gradedOfferingId = createOffering("T8-CS112", "数据结构", 5);
        long pendingOfferingId = createOffering("T8-CS113", "操作系统", 5);
        enroll(gradedOfferingId, studentToken, studentId, "T8-S001");
        enroll(pendingOfferingId, studentToken, studentId, "T8-S001");
        submitGrades(gradedOfferingId, teacherToken, "[" + grade(studentId, "81") + "]")
                .andExpect(status().isOk());

        String detail = mockMvc.perform(authed(get("/api/students/" + studentId), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrollments", hasSize(2)))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Map<String, Object> graded = enrollmentOfOffering(detail, gradedOfferingId);
        assertThat(graded.get("courseCode")).isEqualTo("T8-CS112");
        assertThat(graded.get("courseName")).isEqualTo("数据结构");
        assertThat(graded.get("termName")).isEqualTo("T8 成绩学期");
        assertThat(graded.get("score")).isEqualTo(81);
        Map<String, Object> pending = enrollmentOfOffering(detail, pendingOfferingId);
        assertThat(pending).containsKey("score");
        assertThat(pending.get("score")).isNull();

        mockMvc.perform(authed(get("/api/students/" + studentId), studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrollments", hasSize(2)))
                .andExpect(jsonPath("$.studentNo").value("T8-S001"));

        mockMvc.perform(authed(get("/api/students/" + studentId), otherStudentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    private ResultActions submitGrades(long offeringId, String token, String grades) throws Exception {
        return mockMvc.perform(authed(put("/api/offerings/" + offeringId + "/grades"), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(gradesBody(grades)));
    }

    private String gradesBody(String grades) {
        return "{\"grades\":" + grades + "}";
    }

    private String grade(long studentId, String score) {
        return "{\"studentId\":" + studentId + ",\"score\":" + score + "}";
    }

    private Integer scoreOf(String body, long studentId) {
        return (Integer) itemOfStudent(body, studentId).get("score");
    }

    private Map<String, Object> itemOfStudent(String body, long studentId) {
        List<Map<String, Object>> items = JsonPath.read(body, "$");
        return items.stream()
                .filter(item -> studentId == ((Number) item.get("studentId")).longValue())
                .findFirst()
                .orElseThrow(() -> new AssertionError("响应中缺少学生 " + studentId));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> itemOfOffering(String body, long offeringId) {
        List<Map<String, Object>> items = JsonPath.read(body, "$");
        return items.stream()
                .filter(item -> offeringId == ((Number) item.get("offeringId")).longValue())
                .findFirst()
                .orElseThrow(() -> new AssertionError("响应中缺少开课 " + offeringId));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> enrollmentOfOffering(String body, long offeringId) {
        List<Map<String, Object>> items = JsonPath.read(body, "$.enrollments");
        return items.stream()
                .filter(item -> offeringId == ((Number) item.get("offeringId")).longValue())
                .findFirst()
                .orElseThrow(() -> new AssertionError("详情中缺少开课 " + offeringId + " 的选课记录"));
    }

    private long enroll(long offeringId, String token, long expectedStudentId, String expectedStudentNo)
            throws Exception {
        String body = mockMvc.perform(authed(post("/api/offerings/" + offeringId + "/enrollments"), token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value((int) expectedStudentId))
                .andExpect(jsonPath("$.studentNo").value(expectedStudentNo))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long insertAccount(String username, String passwordHash, String displayName, String role) {
        jdbcTemplate.update("insert into user_account (username, password_hash, display_name, role, enabled) "
                + "values (?, ?, ?, ?, 1)", username, passwordHash, displayName, role);
        return jdbcTemplate.queryForObject(
                "select id from user_account where username = ?", Long.class, username);
    }

    private long createClass(String name) throws Exception {
        String body = mockMvc.perform(authed(post("/api/classes"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createStudent(String studentNo, String name, long userAccountId) throws Exception {
        String body = mockMvc.perform(authed(post("/api/students"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + studentNo + "\",\"name\":\"" + name
                                + "\",\"gender\":\"FEMALE\",\"classId\":" + classId
                                + ",\"status\":\"ACTIVE\",\"userAccountId\":" + userAccountId + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createTerm(String name, LocalDate startDate, LocalDate endDate) throws Exception {
        String body = mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"startDate\":\"" + startDate
                                + "\",\"endDate\":\"" + endDate + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createOffering(String courseCode, String courseName, int capacity) throws Exception {
        long courseId = createCourse(courseCode, courseName, "3.0");
        String body = mockMvc.perform(authed(post("/api/offerings"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + ",\"termId\":" + termId
                                + ",\"teacherId\":" + teacherId + ",\"capacity\":" + capacity + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createCourse(String code, String name, String credits) throws Exception {
        String body = mockMvc.perform(authed(post("/api/courses"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\",\"name\":\"" + name + "\",\"credits\":" + credits + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private String login(String username) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(body, "$.token");
    }

    private MockHttpServletRequestBuilder authed(MockHttpServletRequestBuilder builder, String token) {
        return builder.header("Authorization", "Bearer " + token);
    }
}
