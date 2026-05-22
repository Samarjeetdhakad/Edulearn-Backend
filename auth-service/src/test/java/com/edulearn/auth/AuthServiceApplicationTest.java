package com.edulearn.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.edulearn.auth.entity.User;
import com.edulearn.auth.repository.UserRepository;

class AuthServiceApplicationTest {

    @Test
    void mainDelegatesToSpringApplicationRun() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            AuthServiceApplication.main(new String[] {"--spring.profiles.active=test"});

            springApplication.verify(
                () -> SpringApplication.run(AuthServiceApplication.class, new String[] {"--spring.profiles.active=test"})
            );
        }
    }

    @Test
    void seedAdminUserCreatesDefaultAdminWhenMissing() throws Exception {
        AuthServiceApplication application = applicationWithAdminCredentials();
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        when(userRepository.findByEmail("admin@edulearn.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-secret");
        CommandLineRunner runner = application.seedAdminUser(userRepository, passwordEncoder);

        runner.run();

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getEmail()).isEqualTo("admin@edulearn.com");
        assertThat(savedUser.getFullName()).isEqualTo("System Administrator");
        assertThat(savedUser.getPasswordHash()).isEqualTo("encoded-secret");
        assertThat(savedUser.getRole()).isEqualTo(User.Role.ADMIN);
        assertThat(savedUser.getProvider()).isEqualTo("LOCAL");
    }

    @Test
    void seedAdminUserUpgradesExistingUserToAdmin() throws Exception {
        AuthServiceApplication application = applicationWithAdminCredentials();
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        User existingUser = User.builder()
            .userId(7)
            .fullName("Existing User")
            .email("admin@edulearn.com")
            .passwordHash("old-hash")
            .role(User.Role.STUDENT)
            .provider("LOCAL")
            .build();
        when(userRepository.findByEmail("admin@edulearn.com")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-secret");
        CommandLineRunner runner = application.seedAdminUser(userRepository, passwordEncoder);

        runner.run();

        verify(userRepository).save(existingUser);
        assertThat(existingUser.getRole()).isEqualTo(User.Role.ADMIN);
        assertThat(existingUser.getPasswordHash()).isEqualTo("encoded-secret");
    }

    private AuthServiceApplication applicationWithAdminCredentials() throws Exception {
        AuthServiceApplication application = new AuthServiceApplication();
        setField(application, "adminEmail", "admin@edulearn.com");
        setField(application, "adminPassword", "secret123");
        return application;
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
