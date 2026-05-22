package com.edulearn.discussion.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SwaggerConfigTest {

    private final SwaggerConfig swaggerConfig = new SwaggerConfig();

    @Test
    void discussionServiceOpenAPI_shouldExposeExpectedMetadata() {
        OpenAPI openAPI = swaggerConfig.discussionServiceOpenAPI();

        assertEquals("Discussion Service API", openAPI.getInfo().getTitle());
        assertEquals("EduLearn LMS - Discussion Threads & Replies Service", openAPI.getInfo().getDescription());
        assertEquals("1.0.0", openAPI.getInfo().getVersion());
    }
}
