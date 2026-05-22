package com.edulearn.lesson.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI lessonServiceOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Lesson Service API")
                .description("EduLearn LMS - Lesson & Content Management Service")
                .version("1.0.0"));
    }
}
