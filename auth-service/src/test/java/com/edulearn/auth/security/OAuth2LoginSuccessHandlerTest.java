package com.edulearn.auth.security;

import com.edulearn.auth.config.JwtUtil;
import com.edulearn.auth.entity.User;
import com.edulearn.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OAuth2LoginSuccessHandlerTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    private OAuth2LoginSuccessHandler successHandler;

    @BeforeEach
    void setUp() {
        successHandler = new OAuth2LoginSuccessHandler(jwtUtil, userRepository);
    }

    @Test
    void onAuthenticationSuccessShouldRedirectToFrontendWithTokensAndProfile() throws Exception {
        OAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("email", "john@example.com"),
                "email"
        );
        User user = User.builder()
                .userId(1)
                .fullName("John Doe")
                .email("john@example.com")
                .role(User.Role.STUDENT)
                .build();

        when(authentication.getPrincipal()).thenReturn(principal);
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generateAccessToken(user)).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(user)).thenReturn("refresh-token");

        MockHttpServletResponse response = new MockHttpServletResponse();
        successHandler.onAuthenticationSuccess(
                new MockHttpServletRequest(),
                response,
                authentication
        );

        assertThat(response.getRedirectedUrl()).contains("http://localhost:3000/oauth2/redirect");
        assertThat(response.getRedirectedUrl()).contains("accessToken=access-token");
        assertThat(response.getRedirectedUrl()).contains("refreshToken=refresh-token");
        assertThat(response.getRedirectedUrl()).contains("userId=1");
        assertThat(response.getRedirectedUrl()).contains("email=john@example.com");
        assertThat(response.getRedirectedUrl()).contains("role=STUDENT");
    }

    @Test
    void onAuthenticationSuccessShouldThrowWhenUserCannotBeFound() {
        OAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("email", "missing@example.com"),
                "email"
        );

        when(authentication.getPrincipal()).thenReturn(principal);
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> successHandler.onAuthenticationSuccess(
                        new MockHttpServletRequest(),
                        new MockHttpServletResponse(),
                        authentication
                )
        );

        assertThat(exception.getMessage()).isEqualTo("User not found after OAuth2 login");
    }
}
