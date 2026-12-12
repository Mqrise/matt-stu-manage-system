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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 班级与学生管理的 API 层集成测试：覆盖班级 CRUD 与名称唯一、删除仍有学生的班级、
 * 学生 CRUD 与学号唯一、软删除后不可见、搜索筛选分页、学生档案的越权访问以及角色限制。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClassroomStudentApiTest {

    private static final String ADMIN_USERNAME = "admin";

    private static final String ADMIN_PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 管理员可以新增查询修改与删除班级() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);

        String created = mockMvc.perform(createClassRequest(token, "软件 2401"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("软件 2401"))
                .andExpect(jsonPath("$.studentCount").value(0))
                .andReturn().getResponse().getContentAsString();
        Long id = idOf(created);

        mockMvc.perform(get("/api/classes/{id}", id).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("软件 2401"));

        mockMvc.perform(put("/api/classes/{id}", id)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(classBody("软件 2402")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("软件 2402"));

        mockMvc.perform(delete("/api/classes/{id}", id).header("Authorization", bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/classes/{id}", id).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 班级名称重复返回409() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long first = createClass(token, "网络 2401");
        Long second = createClass(token, "网络 2402");

        mockMvc.perform(createClassRequest(token, "网络 2401"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("班级名称已存在"));

        mockMvc.perform(put("/api/classes/{id}", second)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(classBody("网络 2401")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        // 保持原名提交不应被判定为重复
        mockMvc.perform(put("/api/classes/{id}", first)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(classBody("网络 2401")))
                .andExpect(status().isOk());
    }

    @Test
    void 班级不存在时返回404() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);

        mockMvc.perform(get("/api/classes/{id}", 999999).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/classes/{id}", 999999)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(classBody("不存在")))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/classes/{id}", 999999).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 班级名称为空返回400() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);

        mockMvc.perform(createClassRequest(token, "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void 删除仍有学生的班级返回409() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classId = createClass(token, "软件 2403");
        createStudent(token, "2024101", "张三", classId);

        mockMvc.perform(delete("/api/classes/{id}", classId).header("Authorization", bearer(token)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("班级下仍有学生，无法删除"));
    }

    @Test
    void 班级列表统计未删除学生数并支持分页() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classA = createClass(token, "统计 2401");
        Long classB = createClass(token, "统计 2402");
        createStudent(token, "2024201", "李四", classA);
        createStudent(token, "2024202", "王五", classA);

        mockMvc.perform(get("/api/classes").param("page", "1").param("size", "1")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").isNumber())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.records.length()").value(1));

        mockMvc.perform(get("/api/classes/{id}", classA).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentCount").value(2));

        mockMvc.perform(get("/api/classes/{id}", classB).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentCount").value(0));
    }

    @Test
    void 班级可保存年级与班主任() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);

        String created = mockMvc.perform(post("/api/classes")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(classBody("软件 2414", "2024 级", "陈老师")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.grade").value("2024 级"))
                .andExpect(jsonPath("$.headTeacher").value("陈老师"))
                .andReturn().getResponse().getContentAsString();
        Long id = idOf(created);

        mockMvc.perform(put("/api/classes/{id}", id)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(classBody("软件 2414", "2025 级", "")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value("2025 级"))
                .andExpect(jsonPath("$.headTeacher").isEmpty());
    }

    @Test
    void 学生可以读取自己所属的班级() throws Exception {
        String adminToken = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long ownClass = createClass(adminToken, "软件 2415");
        Long otherClass = createClass(adminToken, "软件 2416");
        Long accountId = insertUser("student-class-own", "STUDENT");
        createStudentWithAccount(adminToken, "2024951", "班级学生", ownClass, accountId);

        String studentToken = login("student-class-own", ADMIN_PASSWORD);
        mockMvc.perform(get("/api/classes/{id}", ownClass).header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("软件 2415"));

        mockMvc.perform(get("/api/classes/{id}", otherClass).header("Authorization", bearer(studentToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void 管理员可以新增查询修改与删除学生() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classId = createClass(token, "软件 2404");

        String created = mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024301", "赵六", "FEMALE", classId, "ACTIVE",
                                "\"phone\":\"13800000001\",\"enrollmentDate\":\"2024-09-01\"")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentNo").value("2024301"))
                .andExpect(jsonPath("$.name").value("赵六"))
                .andExpect(jsonPath("$.gender").value("FEMALE"))
                .andExpect(jsonPath("$.classId").value(classId))
                .andExpect(jsonPath("$.className").value("软件 2404"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.phone").value("13800000001"))
                .andExpect(jsonPath("$.enrollmentDate").value("2024-09-01"))
                .andReturn().getResponse().getContentAsString();
        Long studentId = idOf(created);

        mockMvc.perform(get("/api/students/{id}", studentId).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(studentId))
                .andExpect(jsonPath("$.className").value("软件 2404"));

        mockMvc.perform(put("/api/students/{id}", studentId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024301", "赵六六", "FEMALE", classId, "SUSPENDED", null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("赵六六"))
                .andExpect(jsonPath("$.status").value("SUSPENDED"));

        mockMvc.perform(delete("/api/students/{id}", studentId).header("Authorization", bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/students/{id}", studentId).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());

        Integer deleted = jdbcTemplate.queryForObject(
                "select deleted from student where id = ?", Integer.class, studentId);
        assertThat(deleted).isEqualTo(1);
    }

    @Test
    void 学号重复返回409() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classId = createClass(token, "软件 2405");
        Long studentId = createStudent(token, "2024401", "钱七", classId);

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024401", "孙八", "MALE", classId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        mockMvc.perform(put("/api/students/{id}", studentId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024401", "钱七", "MALE", classId)))
                .andExpect(status().isOk());
    }

    @Test
    void 删除学生后列表不可见且关联账号被禁用() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classId = createClass(token, "软件 2406");
        Long userId = insertUser("student-deleted", "STUDENT");
        Long studentId = createStudentWithAccount(token, "2024501", "周九", classId, userId);

        mockMvc.perform(delete("/api/students/{id}", studentId).header("Authorization", bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/students").param("keyword", "周九").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));

        Integer enabled = jdbcTemplate.queryForObject(
                "select enabled from user_account where id = ?", Integer.class, userId);
        assertThat(enabled).isEqualTo(0);
    }

    @Test
    void 学生列表支持关键字搜索与班级状态筛选() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classA = createClass(token, "软件 2407");
        Long classB = createClass(token, "软件 2408");
        createStudent(token, "2024601", "张三", classA);
        createStudent(token, "2024602", "李四", classA, "SUSPENDED");
        createStudent(token, "2024603", "张伟", classB);

        mockMvc.perform(get("/api/students").param("keyword", "张").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].name", everyItem(containsString("张"))))
                .andExpect(jsonPath("$.records[*].name", hasItem("张三")))
                .andExpect(jsonPath("$.records[*].name", hasItem("张伟")));

        mockMvc.perform(get("/api/students").param("keyword", "2024602").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.records[0].name").value("李四"));

        mockMvc.perform(get("/api/students").param("classId", String.valueOf(classA))
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.records[0].className").value("软件 2407"));

        mockMvc.perform(get("/api/students").param("status", "SUSPENDED").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[*].status", everyItem(is("SUSPENDED"))))
                .andExpect(jsonPath("$.records[*].studentNo", hasItem("2024602")));

        mockMvc.perform(get("/api/students")
                        .param("classId", String.valueOf(classB))
                        .param("status", "ACTIVE")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.records[0].name").value("张伟"));
    }

    @Test
    void 学生列表分页返回总数与页码() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classId = createClass(token, "软件 2409");
        createStudent(token, "2024701", "甲", classId);
        createStudent(token, "2024702", "乙", classId);
        createStudent(token, "2024703", "丙", classId);

        mockMvc.perform(get("/api/students").param("page", "1").param("size", "2")
                        .param("classId", String.valueOf(classId))
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.records.length()").value(2));

        mockMvc.perform(get("/api/students").param("page", "2").param("size", "2")
                        .param("classId", String.valueOf(classId))
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records.length()").value(1));
    }

    @Test
    void 学生只能读取自己的档案() throws Exception {
        String adminToken = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classId = createClass(adminToken, "软件 2410");
        Long ownerId = insertUser("student-owner", "STUDENT");
        Long otherId = insertUser("student-other", "STUDENT");
        Long otherStudentId = createStudentWithAccount(adminToken, "2024802", "其他学生", classId, otherId);
        Long ownStudentId = createStudentWithAccount(adminToken, "2024801", "本人", classId, ownerId);

        String studentToken = login("student-owner", ADMIN_PASSWORD);
        mockMvc.perform(get("/api/students/{id}", ownStudentId).header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNo").value("2024801"));

        mockMvc.perform(get("/api/students/{id}", otherStudentId).header("Authorization", bearer(studentToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        insertUser("teacher-reader", "TEACHER");
        String teacherToken = login("teacher-reader", ADMIN_PASSWORD);
        mockMvc.perform(get("/api/students/{id}", ownStudentId).header("Authorization", bearer(teacherToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void 学生读取不存在的档案返回404() throws Exception {
        insertUser("student-404", "STUDENT");
        String studentToken = login("student-404", ADMIN_PASSWORD);

        mockMvc.perform(get("/api/students/{id}", 999999).header("Authorization", bearer(studentToken)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void 学生无权访问学生列表与写接口() throws Exception {
        String adminToken = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classId = createClass(adminToken, "软件 2412");
        Long studentId = createStudent(adminToken, "2024901", "权限学生", classId);
        insertUser("student-list", "STUDENT");
        String studentToken = login("student-list", ADMIN_PASSWORD);

        mockMvc.perform(get("/api/students").header("Authorization", bearer(studentToken)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(studentToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024999", "越权", "MALE", classId)))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/students/{id}", studentId)
                        .header("Authorization", bearer(studentToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024901", "越权", "MALE", classId)))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/students/{id}", studentId).header("Authorization", bearer(studentToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void 学生无权访问班级接口() throws Exception {
        insertUser("student-class-api", "STUDENT");
        String studentToken = login("student-class-api", ADMIN_PASSWORD);

        mockMvc.perform(get("/api/classes").header("Authorization", bearer(studentToken)))
                .andExpect(status().isForbidden());
        mockMvc.perform(createClassRequest(studentToken, "越权班级"))
                .andExpect(status().isForbidden());
    }

    @Test
    void 未登录访问班级与学生接口返回401() throws Exception {
        mockMvc.perform(get("/api/classes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mockMvc.perform(get("/api/students/{id}", 1))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 学生参数校验失败返回400() throws Exception {
        String token = login(ADMIN_USERNAME, ADMIN_PASSWORD);
        Long classId = createClass(token, "软件 2413");

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"2024998\",\"gender\":\"MALE\",\"classId\":" + classId
                                + ",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024997", "非法性别", "UNKNOWN", classId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024996", "非法状态", "MALE", classId, "UNKNOWN", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody("2024995", "无此班级", "MALE", 999999L)))
                .andExpect(status().isNotFound());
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

    private MockHttpServletRequestBuilder createClassRequest(String token, String name) {
        return post("/api/classes")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(classBody(name));
    }

    private String classBody(String name) {
        return "{\"name\":\"" + name + "\"}";
    }

    private String classBody(String name, String grade, String headTeacher) {
        return "{\"name\":\"" + name + "\",\"grade\":\"" + grade
                + "\",\"headTeacher\":\"" + headTeacher + "\"}";
    }

    private Long createClass(String token, String name) throws Exception {
        String body = mockMvc.perform(createClassRequest(token, name))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idOf(body);
    }

    private Long createStudent(String token, String studentNo, String name, Long classId) throws Exception {
        return createStudent(token, studentNo, name, classId, "ACTIVE");
    }

    private Long createStudent(String token, String studentNo, String name, Long classId, String status)
            throws Exception {
        String body = mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody(studentNo, name, "MALE", classId, status, null)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idOf(body);
    }

    private Long createStudentWithAccount(String token, String studentNo, String name, Long classId, Long userId)
            throws Exception {
        String body = mockMvc.perform(post("/api/students")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody(studentNo, name, "MALE", classId, "ACTIVE",
                                "\"userAccountId\":" + userId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idOf(body);
    }

    private String studentBody(String studentNo, String name, String gender, Long classId) {
        return studentBody(studentNo, name, gender, classId, "ACTIVE", null);
    }

    private String studentBody(String studentNo, String name, String gender, Long classId, String status,
            String extraFields) {
        StringBuilder body = new StringBuilder("{\"studentNo\":\"")
                .append(studentNo)
                .append("\",\"name\":\"")
                .append(name)
                .append("\",\"gender\":\"")
                .append(gender)
                .append("\",\"classId\":")
                .append(classId)
                .append(",\"status\":\"")
                .append(status)
                .append('"');
        if (extraFields != null && !extraFields.isBlank()) {
            body.append(',').append(extraFields);
        }
        return body.append('}').toString();
    }

    private Long insertUser(String username, String role) {
        String passwordHash = jdbcTemplate.queryForObject(
                "select password_hash from user_account where username = ?", String.class, ADMIN_USERNAME);
        jdbcTemplate.update("insert into user_account (username, password_hash, display_name, role, enabled) "
                + "values (?, ?, ?, ?, 1)", username, passwordHash, username, role);
        return jdbcTemplate.queryForObject("select id from user_account where username = ?", Long.class, username);
    }

    private Long idOf(String json) {
        return Long.valueOf(JsonPath.read(json, "$.id").toString());
    }
}
