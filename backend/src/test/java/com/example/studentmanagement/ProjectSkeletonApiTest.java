package com.example.studentmanagement;

import com.example.studentmanagement.common.api.PageQuery;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 工程骨架的 API 层集成测试：走完整调用链并连接本地 MySQL，用于验证 Flyway、统一错误响应、
 * 分页参数解析与 CORS 白名单在本工单内已经可用。
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProjectSkeletonApiTest {

    private static final String FRONTEND_ORIGIN = "http://localhost:5173";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 健康检查返回200() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void 基线迁移在版本表中记录成功() {
        Integer applied = jdbcTemplate.queryForObject(
                "select count(*) from flyway_schema_history where version = '1' and success = 1", Integer.class);

        assertThat(applied).isEqualTo(1);
    }

    @Test
    void 访问不存在的路径返回统一404() throws Exception {
        mockMvc.perform(get("/api/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void 访问不存在的资源返回统一404() throws Exception {
        mockMvc.perform(get("/probe/items/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("资源不存在"));
    }

    @Test
    void 分页参数缺省时使用默认值() throws Exception {
        mockMvc.perform(get("/probe/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void 分页参数可被解析() throws Exception {
        mockMvc.perform(get("/probe/items").param("page", "3").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(3))
                .andExpect(jsonPath("$.size").value(50));
    }

    @Test
    void 分页参数越界返回400() throws Exception {
        mockMvc.perform(get("/probe/items").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.details.size").isNotEmpty());

        mockMvc.perform(get("/probe/items").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.details.page").isNotEmpty());
    }

    @Test
    void 分页参数类型错误返回400() throws Exception {
        mockMvc.perform(get("/probe/items").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.details.page").isNotEmpty());
    }

    @Test
    void 放行前端开发服务器的跨域请求() throws Exception {
        mockMvc.perform(options("/api/health")
                        .header("Origin", FRONTEND_ORIGIN)
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND_ORIGIN));
    }

    @Test
    void 拒绝其它来源的跨域请求() throws Exception {
        mockMvc.perform(options("/api/health")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    /**
     * 仅测试用探针接口：分页参数与 404 目前还没有真实业务接口承载，用探针验证基座行为。
     */
    @TestConfiguration
    static class ProbeConfig {

        @Bean
        ProbeController probeController() {
            return new ProbeController();
        }
    }

    @RestController
    static class ProbeController {

        @GetMapping("/probe/items")
        Map<String, Object> list(@Valid PageQuery pageQuery) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("page", pageQuery.getPage());
            body.put("size", pageQuery.getSize());
            return body;
        }

        @GetMapping("/probe/items/{id}")
        Map<String, Object> detail(@PathVariable Long id) {
            throw new ResourceNotFoundException("资源不存在");
        }
    }
}
