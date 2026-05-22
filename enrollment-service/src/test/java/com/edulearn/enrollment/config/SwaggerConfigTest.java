package com.edulearn.enrollment.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SwaggerConfigTest {

    private final SwaggerConfig swaggerConfig = new SwaggerConfig();

    @Test
    void enrollmentServiceOpenAPIShouldExposeExpectedMetadata() {
        OpenAPI openAPI = swaggerConfig.enrollmentServiceOpenAPI();

        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Enrollment Service API");
        assertThat(openAPI.getInfo().getDescription())
                .isEqualTo("EduLearn LMS - Student Enrollment & Certificate Issuance Service");
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");
    }
}
