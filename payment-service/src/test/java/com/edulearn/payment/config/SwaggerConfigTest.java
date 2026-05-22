package com.edulearn.payment.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SwaggerConfigTest {

    @Test
    void paymentServiceOpenApiContainsExpectedMetadata() {
        var openApi = new SwaggerConfig().paymentServiceOpenAPI();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("Payment Service API");
        assertThat(openApi.getInfo().getDescription()).contains("Payment & Subscription");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("1.0.0");
    }
}
