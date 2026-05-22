package com.edulearn.lesson;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class LessonServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LessonServiceApplication.class, args);
    }

    @org.springframework.context.annotation.Bean
    public org.springframework.boot.CommandLineRunner initDb(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                jdbcTemplate.execute("ALTER TABLE lessons MODIFY content_url LONGTEXT");
                System.out.println("✅ Successfully altered content_url to LONGTEXT");
            } catch (Exception e) {
                System.out.println("⚠️ Could not alter content_url (might already be applied): " + e.getMessage());
            }
            try {
                jdbcTemplate.execute("ALTER TABLE resources MODIFY file_url LONGTEXT");
                System.out.println("✅ Successfully altered file_url to LONGTEXT");
            } catch (Exception e) {
                System.out.println("⚠️ Could not alter file_url (might already be applied): " + e.getMessage());
            }
        };
    }
}