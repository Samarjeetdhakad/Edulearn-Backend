package com.edulearn.progress.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SwaggerConfigTest {

    @Test
    void progressServiceOpenApiContainsExpectedMetadata() {
        var openApi = new SwaggerConfig().progressServiceOpenAPI();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("Progress Service API");
        assertThat(openApi.getInfo().getDescription()).contains("Progress Tracking & Certificate Verification");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("1.0.0");
    }
}
