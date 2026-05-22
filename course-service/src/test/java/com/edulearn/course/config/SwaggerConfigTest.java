package com.edulearn.course.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SwaggerConfigTest {

    private final SwaggerConfig swaggerConfig = new SwaggerConfig();

    @Test
    void courseServiceOpenAPIShouldExposeExpectedMetadata() {
        OpenAPI openAPI = swaggerConfig.courseServiceOpenAPI();

        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Course Service API");
        assertThat(openAPI.getInfo().getDescription())
                .isEqualTo("EduLearn LMS - Course Catalog, Search & Publishing Service");
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");
    }
}
