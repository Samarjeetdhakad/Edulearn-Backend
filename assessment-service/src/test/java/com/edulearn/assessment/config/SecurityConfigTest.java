package com.edulearn.assessment.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(SecurityConfigTest.TestController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void securityFilterChainAllowsAnonymousRequests() throws Exception {
        mockMvc.perform(get("/test"))
            .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotIn(401, 403));
    }

    @RestController
    static class TestController {
        @GetMapping("/test")
        String test() {
            return "assessment-ok";
        }
    }
}
