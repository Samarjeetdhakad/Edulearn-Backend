package com.edulearn.auth.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;

class AppConfigTest {

    private final AppConfig appConfig = new AppConfig();

    @Test
    void restTemplateShouldReturnPlainRestTemplate() {
        RestTemplate restTemplate = appConfig.restTemplate();

        assertThat(restTemplate).isNotNull();
    }

    @Test
    void corsConfigurationSourceShouldExposeExpectedOriginsAndSettings() {
        CorsConfigurationSource source = appConfig.corsConfigurationSource();

        assertThat(source).isInstanceOf(UrlBasedCorsConfigurationSource.class);
        CorsConfiguration configuration =
                source.getCorsConfiguration(new org.springframework.mock.web.MockHttpServletRequest("GET", "/"));

        assertThat(configuration).isNotNull();
        assertThat(configuration.getAllowedOrigins())
                .containsExactly("http://localhost:3000", "http://localhost:8080");
        assertThat(configuration.getAllowedMethods()).contains("*");
        assertThat(configuration.getAllowedHeaders()).contains("*");
        assertThat(configuration.getAllowCredentials()).isTrue();
    }
}
