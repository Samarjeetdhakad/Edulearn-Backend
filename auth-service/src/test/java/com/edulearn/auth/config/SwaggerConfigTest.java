package com.edulearn.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SwaggerConfigTest {

    private final SwaggerConfig swaggerConfig = new SwaggerConfig();

    @Test
    void authServiceOpenAPIShouldExposeExpectedMetadata() {
        OpenAPI openAPI = swaggerConfig.authServiceOpenAPI();

        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Auth Service API");
        assertThat(openAPI.getInfo().getDescription())
                .isEqualTo("EduLearn LMS - Authentication & User Management Service");
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");
    }
}
