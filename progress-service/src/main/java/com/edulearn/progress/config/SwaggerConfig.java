package com.edulearn.progress.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI progressServiceOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Progress Service API")
                .description("EduLearn LMS - Progress Tracking & Certificate Verification Service")
                .version("1.0.0"));
    }
}
