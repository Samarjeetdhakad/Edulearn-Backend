package com.edulearn.lesson.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SwaggerConfigTest {

    @Test
    void lessonServiceOpenApiContainsExpectedMetadata() {
        var openApi = new SwaggerConfig().lessonServiceOpenAPI();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("Lesson Service API");
        assertThat(openApi.getInfo().getDescription()).contains("Lesson & Content Management");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("1.0.0");
    }
}
