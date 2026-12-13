package com.example.studentmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 交付配置（prod profile）不再放行开发期前端开发服务器的来源，前后端同源访问无需跨域。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prod")
class ProdCorsApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void 交付配置不放行开发期前端来源() throws Exception {
        mockMvc.perform(options("/api/health")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
