package com.example.studentmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 单 jar 交付的静态托管行为：前端路由回退到入口页，接口未知路径仍返回统一 JSON 404。
 * 入口页用 src/test/resources/static/index.html 代替真实构建产物，断言只关心「返回了入口页」。
 */
@SpringBootTest
@AutoConfigureMockMvc
class StaticHostingApiTest {

    private static final String SPA_ENTRY_MARKER = "student-management-spa-entry";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void 根路径返回前端入口页() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void 前端路由返回入口页() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString(SPA_ENTRY_MARKER)));

        mockMvc.perform(get("/admin/students"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString(SPA_ENTRY_MARKER)));
    }

    @Test
    void 接口未知路径仍返回统一JSON404() throws Exception {
        mockMvc.perform(get("/api/not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
