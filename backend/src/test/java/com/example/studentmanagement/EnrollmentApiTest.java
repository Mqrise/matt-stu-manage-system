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

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 选课与退课的 API 层集成测试：覆盖学生本人选课、重复选课与满员 409、退课、
 * 管理员与教师的越权 403，以及名单与「我的选课」的数据范围。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EnrollmentApiTest {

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

    private long otherTeacherId;

    private long studentId;

    private long otherStudentId;

    private long classId;

    @BeforeEach
    void 准备账号档案与凭证() throws Exception {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        teacherId = insertAccount("enroll-teacher", passwordHash, "选课教师", "TEACHER");
        otherTeacherId = insertAccount("enroll-teacher-2", passwordHash, "无关教师", "TEACHER");
        long studentAccountId = insertAccount("enroll-student", passwordHash, "选课学生", "STUDENT");
        long otherStudentAccountId = insertAccount("enroll-student-2", passwordHash, "另一位学生", "STUDENT");

        adminToken = login(ADMIN_USERNAME);
        teacherToken = login("enroll-teacher");
        otherTeacherToken = login("enroll-teacher-2");
        studentToken = login("enroll-student");
        otherStudentToken = login("enroll-student-2");

        classId = createClass("T7 选课班");
        studentId = createStudent("T7-S001", "选课学生", studentAccountId);
        otherStudentId = createStudent("T7-S002", "另一位学生", otherStudentAccountId);
    }

    @Test
    void 学生选课成功后已选人数与满员状态同步变化() throws Exception {
        long offeringId = createOffering("T7-CS101", "数据库原理", 2, currentTermId("T7 当前学期"));

        long enrollmentId = enroll(offeringId, studentToken, studentId, "T7-S001");

        mockMvc.perform(authed(get("/api/offerings/" + offeringId), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(1))
                .andExpect(jsonPath("$.full").value(false));

        enroll(offeringId, otherStudentToken, otherStudentId, "T7-S002");

        mockMvc.perform(authed(get("/api/offerings/" + offeringId), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(2))
                .andExpect(jsonPath("$.full").value(true));

        mockMvc.perform(authed(get("/api/offerings"), adminToken)
                        .param("courseId", String.valueOf(courseIdOfOffering(offeringId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].enrolled").value(2))
                .andExpect(jsonPath("$.records[0].full").value(true));

        org.assertj.core.api.Assertions.assertThat(enrollmentId).isPositive();
    }

    @Test
    void 同一开课重复选课返回409() throws Exception {
        long offeringId = createOffering("T7-CS102", "操作系统", 5, currentTermId("T7 重复学期"));
        enroll(offeringId, studentToken, studentId, "T7-S001");

        mockMvc.perform(authed(post("/api/offerings/" + offeringId + "/enrollments"), studentToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void 开课已满时选课返回409() throws Exception {
        long offeringId = createOffering("T7-CS103", "计算机网络", 1, currentTermId("T7 满员学期"));
        enroll(offeringId, studentToken, studentId, "T7-S001");

        mockMvc.perform(authed(post("/api/offerings/" + offeringId + "/enrollments"), otherStudentToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(1));
    }

    @Test
    void 退课后可以再次选同一开课并恢复原记录() throws Exception {
        long offeringId = createOffering("T7-CS112", "复选课程", 5, currentTermId("T7 复选学期"));
        long firstEnrollmentId = enroll(offeringId, studentToken, studentId, "T7-S001");

        mockMvc.perform(authed(delete("/api/enrollments/" + firstEnrollmentId), studentToken))
                .andExpect(status().isOk());

        long secondEnrollmentId = enroll(offeringId, studentToken, studentId, "T7-S001");
        org.assertj.core.api.Assertions.assertThat(secondEnrollmentId).isEqualTo(firstEnrollmentId);

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/enrollments"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentNo").value("T7-S001"));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(1));
    }

    @Test
    void 已结束学期的开课不能选课() throws Exception {
        long pastTermId = createTerm("T7 结束学期", LocalDate.now().minusDays(200), LocalDate.now().minusDays(150));
        long offeringId = createOffering("T7-CS113", "过期课程", 5, pastTermId);

        mockMvc.perform(authed(post("/api/offerings/" + offeringId + "/enrollments"), studentToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/enrollments"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void 管理员与教师不能为自己选课() throws Exception {
        long offeringId = createOffering("T7-CS104", "编译原理", 5, currentTermId("T7 越权学期"));

        for (String token : new String[]{adminToken, teacherToken}) {
            mockMvc.perform(authed(post("/api/offerings/" + offeringId + "/enrollments"), token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    @Test
    void 学生退课后已选人数同步减少并且不能重复退课() throws Exception {
        long offeringId = createOffering("T7-CS105", "软件工程", 5, currentTermId("T7 退课学期"));
        long enrollmentId = enroll(offeringId, studentToken, studentId, "T7-S001");

        mockMvc.perform(authed(delete("/api/enrollments/" + enrollmentId), studentToken))
                .andExpect(status().isOk());

        mockMvc.perform(authed(get("/api/offerings/" + offeringId), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(0))
                .andExpect(jsonPath("$.full").value(false));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/enrollments"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(authed(delete("/api/enrollments/" + enrollmentId), studentToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 学生不能退掉他人的选课记录() throws Exception {
        long offeringId = createOffering("T7-CS106", "算法设计", 5, currentTermId("T7 他人退课学期"));
        long enrollmentId = enroll(offeringId, studentToken, studentId, "T7-S001");

        mockMvc.perform(authed(delete("/api/enrollments/" + enrollmentId), otherStudentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(1));
    }

    @Test
    void 管理员与教师不能退课() throws Exception {
        long offeringId = createOffering("T7-CS107", "信息安全", 5, currentTermId("T7 教师退课学期"));
        long enrollmentId = enroll(offeringId, studentToken, studentId, "T7-S001");

        for (String token : new String[]{adminToken, teacherToken, otherTeacherToken}) {
            mockMvc.perform(authed(delete("/api/enrollments/" + enrollmentId), token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    @Test
    void 选课与退课的资源不存在时返回404() throws Exception {
        mockMvc.perform(authed(post("/api/offerings/999999/enrollments"), studentToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mockMvc.perform(authed(delete("/api/enrollments/999999"), studentToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 未绑定学生档案的账号不能选课() throws Exception {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        insertAccount("enroll-student-3", passwordHash, "无档案学生", "STUDENT");
        String token = login("enroll-student-3");
        long offeringId = createOffering("T7-CS108", "人工智能", 5, currentTermId("T7 无档案学期"));

        mockMvc.perform(authed(post("/api/offerings/" + offeringId + "/enrollments"), token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void 管理员可以读取开课的选课名单() throws Exception {
        long offeringId = createOffering("T7-CS109", "数据库系统", 5, currentTermId("T7 名单学期"));
        enroll(offeringId, studentToken, studentId, "T7-S001");
        enroll(offeringId, otherStudentToken, otherStudentId, "T7-S002");

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/enrollments"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].studentNo", containsInAnyOrder("T7-S001", "T7-S002")))
                .andExpect(jsonPath("$[0].studentName").value("选课学生"))
                .andExpect(jsonPath("$[0].enrolledAt").exists());
    }

    @Test
    void 教师只能读取本人开课的名单() throws Exception {
        long offeringId = createOffering("T7-CS110", "软件测试", 5, currentTermId("T7 教师名单学期"));
        enroll(offeringId, studentToken, studentId, "T7-S001");

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/enrollments"), teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentNo").value("T7-S001"));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/enrollments"), otherTeacherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(authed(get("/api/offerings/999999/enrollments"), adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 学生不能读取开课名单() throws Exception {
        long offeringId = createOffering("T7-CS111", "分布式系统", 5, currentTermId("T7 学生名单学期"));

        mockMvc.perform(authed(get("/api/offerings/" + offeringId + "/enrollments"), studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void 学生可以查看自己的已选可选与历史选课() throws Exception {
        long pastTermId = createTerm("T7 历史学期", LocalDate.now().minusDays(200), LocalDate.now().minusDays(150));
        long currentTermId = currentTermId("T7 我的当前学期");
        long enrolledOfferingId = createOffering("T7-M1", "已选课程", 2, currentTermId);
        long availableOfferingId = createOffering("T7-M2", "可选课程", 1, currentTermId);
        long historyOfferingId = createOffering("T7-M3", "历史课程", 30, pastTermId);

        long enrollmentId = enroll(enrolledOfferingId, studentToken, studentId, "T7-S001");
        // 已结束学期不能再选课，历史选课记录直接落库构造
        jdbcTemplate.update("insert into enrollment (student_id, offering_id) values (?, ?)",
                studentId, historyOfferingId);
        enroll(availableOfferingId, otherStudentToken, otherStudentId, "T7-S002");

        String body = mockMvc.perform(authed(get("/api/me/enrollments"), studentToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Integer enrolledId = (int) enrolledOfferingId;
        Integer availableId = (int) availableOfferingId;
        Integer historyId = (int) historyOfferingId;

        org.assertj.core.api.Assertions.assertThat(this.<Integer>idsOf(body, "$.enrolled[*].offering.id"))
                .contains(enrolledId)
                .doesNotContain(availableId, historyId);
        org.assertj.core.api.Assertions.assertThat(this.<Integer>idsOf(body, "$.available[*].offering.id"))
                .contains(availableId)
                .doesNotContain(enrolledId, historyId);
        org.assertj.core.api.Assertions.assertThat(this.<Integer>idsOf(body, "$.history[*].offering.id"))
                .contains(historyId)
                .doesNotContain(enrolledId, availableId);

        java.util.Map<String, Object> enrolledItem = findItem(body, "$.enrolled", enrolledId);
        org.assertj.core.api.Assertions.assertThat(enrolledItem.get("enrollmentId"))
                .isEqualTo((int) enrollmentId);
        java.util.Map<String, Object> enrolledOffering = offeringOf(enrolledItem);
        org.assertj.core.api.Assertions.assertThat(enrolledOffering.get("courseCode")).isEqualTo("T7-M1");
        org.assertj.core.api.Assertions.assertThat(enrolledOffering.get("capacity")).isEqualTo(2);
        org.assertj.core.api.Assertions.assertThat(enrolledOffering.get("enrolled")).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(enrolledOffering.get("full")).isEqualTo(false);

        java.util.Map<String, Object> availableItem = findItem(body, "$.available", availableId);
        org.assertj.core.api.Assertions.assertThat(availableItem.get("enrollmentId")).isNull();
        java.util.Map<String, Object> availableOffering = offeringOf(availableItem);
        org.assertj.core.api.Assertions.assertThat(availableOffering.get("enrolled")).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(availableOffering.get("full")).isEqualTo(true);
    }

    @Test
    void 管理员与教师不能读取我的选课() throws Exception {
        for (String token : new String[]{adminToken, teacherToken}) {
            mockMvc.perform(authed(get("/api/me/enrollments"), token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    private <T> java.util.List<T> idsOf(String body, String path) {
        return JsonPath.read(body, path);
    }

    @SuppressWarnings("unchecked")
    private java.util.Map<String, Object> findItem(String body, String path, Integer offeringId) {
        java.util.List<java.util.Map<String, Object>> items = JsonPath.read(body, path);
        return items.stream()
                .filter(item -> offeringId.equals(offeringOf(item).get("id")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("响应中缺少开课 " + offeringId));
    }

    @SuppressWarnings("unchecked")
    private java.util.Map<String, Object> offeringOf(java.util.Map<String, Object> item) {
        return (java.util.Map<String, Object>) item.get("offering");
    }

    private long enroll(long offeringId, String token, long expectedStudentId, String expectedStudentNo)
            throws Exception {
        String body = mockMvc.perform(authed(post("/api/offerings/" + offeringId + "/enrollments"), token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value((int) expectedStudentId))
                .andExpect(jsonPath("$.studentNo").value(expectedStudentNo))
                .andExpect(jsonPath("$.offeringId").value((int) offeringId))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long courseIdOfOffering(long offeringId) {
        return jdbcTemplate.queryForObject("select course_id from offering where id = ?", Long.class, offeringId);
    }

    private long currentTermId(String name) throws Exception {
        return createTerm(name, LocalDate.now().minusDays(10), LocalDate.now().plusDays(80));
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
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createStudent(String studentNo, String name, long userAccountId) throws Exception {
        String body = mockMvc.perform(authed(post("/api/students"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + studentNo + "\",\"name\":\"" + name
                                + "\",\"gender\":\"FEMALE\",\"classId\":" + classId
                                + ",\"status\":\"ACTIVE\",\"userAccountId\":" + userAccountId + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createCourse(String code, String name, String credits) throws Exception {
        String body = mockMvc.perform(authed(post("/api/courses"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\",\"name\":\"" + name + "\",\"credits\":" + credits + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createTerm(String name, LocalDate startDate, LocalDate endDate) throws Exception {
        String body = mockMvc.perform(authed(post("/api/terms"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"startDate\":\"" + startDate
                                + "\",\"endDate\":\"" + endDate + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createOffering(String courseCode, String courseName, int capacity, long termId) throws Exception {
        long courseId = createCourse(courseCode, courseName, "3.0");
        String body = mockMvc.perform(authed(post("/api/offerings"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + ",\"termId\":" + termId
                                + ",\"teacherId\":" + teacherId + ",\"capacity\":" + capacity + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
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
}
