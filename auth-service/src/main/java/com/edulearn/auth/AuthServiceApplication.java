package com.edulearn.auth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.edulearn.auth.entity.User;
import com.edulearn.auth.repository.UserRepository;

@SpringBootApplication
@EnableDiscoveryClient
public class AuthServiceApplication {

    @org.springframework.beans.factory.annotation.Value("${app.admin.email}")
    private String adminEmail;

    @org.springframework.beans.factory.annotation.Value("${app.admin.password}")
    private String adminPassword;

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            User admin = userRepository.findByEmail(adminEmail).orElse(null);
            
            if (admin == null) {
                admin = User.builder()
                        .fullName("System Administrator")
                        .email(adminEmail)
                        .passwordHash(passwordEncoder.encode(adminPassword))
                        .role(User.Role.ADMIN)
                        .provider("LOCAL")
                        .build();
                userRepository.save(admin);
                System.out.println("Default admin user seeded successfully.");
            } else {
                // Force update role and password in case it was created as a student earlier
                admin.setRole(User.Role.ADMIN);
                admin.setPasswordHash(passwordEncoder.encode(adminPassword));
                userRepository.save(admin);
                System.out.println("Admin user updated successfully.");
            }
        };
    }
}