package com.edulearn.notification.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SwaggerConfigTest {

    @Test
    void notificationServiceOpenApiContainsExpectedMetadata() {
        var openApi = new SwaggerConfig().notificationServiceOpenAPI();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("Notification Service API");
        assertThat(openApi.getInfo().getDescription()).contains("Email & Notification");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("1.0.0");
    }
}
