package com.edulearn;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.test.web.servlet.MockMvc;
@WebMvcTest(controllers = TestEndpointsController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InMemoryUserDetailsManager userDetailsManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void passwordEncoderUsesBcrypt() {
        String encoded = passwordEncoder.encode("edulearn123");

        assertThat(passwordEncoder.matches("edulearn123", encoded)).isTrue();
        assertThat(encoded).startsWith("$2");
    }

    @Test
    void userDetailsServiceExposesConfiguredAdminUser() {
        UserDetails admin = userDetailsManager.loadUserByUsername("admin");

        assertThat(admin.getUsername()).isEqualTo("admin");
        assertThat(admin.getAuthorities())
            .extracting(Object::toString)
            .containsExactly("ROLE_ADMIN");
        assertThat(passwordEncoder.matches("edulearn123", admin.getPassword())).isTrue();
    }

    @Test
    void healthEndpointAllowsAnonymousAccess() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
            .andExpect(content().string("health-ok"));
    }

    @Test
    void infoEndpointAllowsAnonymousAccess() throws Exception {
        mockMvc.perform(get("/actuator/info"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
            .andExpect(content().string("info-ok"));
    }

    @Test
    void otherEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/secured"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedRequestsSucceedWithConfiguredBasicCredentials() throws Exception {
        mockMvc.perform(get("/secured").with(httpBasic("admin", "edulearn123")))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
            .andExpect(content().string("secured-ok"));
    }
}
