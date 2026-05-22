package com.edulearn.auth.config;

import com.edulearn.auth.security.CustomOAuth2UserService;
import com.edulearn.auth.security.OAuth2LoginSuccessHandler;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class SecurityConfigTest {

    @Test
    void passwordEncoderShouldReturnBcryptEncoderThatMatchesHashes() {
        SecurityConfig securityConfig = new SecurityConfig(
                mock(CustomOAuth2UserService.class),
                mock(OAuth2LoginSuccessHandler.class),
                mock(ClientRegistrationRepository.class)
        );

        PasswordEncoder passwordEncoder = securityConfig.passwordEncoder();

        assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
        String hash = passwordEncoder.encode("password123");
        assertThat(passwordEncoder.matches("password123", hash)).isTrue();
    }
}
