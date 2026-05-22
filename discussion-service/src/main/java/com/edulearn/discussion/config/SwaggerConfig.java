package com.edulearn.discussion.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI discussionServiceOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Discussion Service API")
                .description("EduLearn LMS - Discussion Threads & Replies Service")
                .version("1.0.0"));
    }
}
