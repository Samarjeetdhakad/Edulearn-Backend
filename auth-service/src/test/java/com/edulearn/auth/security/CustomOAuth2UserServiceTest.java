package com.edulearn.auth.security;

import com.edulearn.auth.entity.User;
import com.edulearn.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistration.Builder;
import org.springframework.security.oauth2.client.registration.ClientRegistration.ProviderDetails.UserInfoEndpoint;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomOAuth2UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private CustomOAuth2UserService customOAuth2UserService;

    @BeforeEach
    void setUp() {
        customOAuth2UserService = new CustomOAuth2UserService(userRepository);
    }

    @Test
    void processOAuth2UserShouldUpdateExistingUser() {
        User existingUser = User.builder()
                .userId(1)
                .email("john@example.com")
                .fullName("Old Name")
                .provider("LOCAL")
                .role(User.Role.STUDENT)
                .enabled(true)
                .build();

        OAuth2User oAuth2User = oauth2User(Map.of(
                "email", "john@example.com",
                "name", "John Doe",
                "sub", "google-123",
                "picture", "https://cdn.example.com/john.png"
        ));

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(existingUser));

        Object result = ReflectionTestUtils.invokeMethod(
                customOAuth2UserService,
                "processOAuth2User",
                userRequest(),
                oAuth2User
        );

        assertThat(result).isEqualTo(oAuth2User);
        assertThat(existingUser.getFullName()).isEqualTo("John Doe");
        assertThat(existingUser.getProvider()).isEqualTo("GOOGLE");
        assertThat(existingUser.getProviderUserId()).isEqualTo("google-123");
        assertThat(existingUser.getProfilePicUrl()).isEqualTo("https://cdn.example.com/john.png");
        verify(userRepository).save(existingUser);
    }

    @Test
    void processOAuth2UserShouldCreateNewUserWhenEmailDoesNotExist() {
        OAuth2User oAuth2User = oauth2User(Map.of(
                "email", "jane@example.com",
                "name", "Jane Doe",
                "sub", "google-999",
                "picture", "https://cdn.example.com/jane.png"
        ));

        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.empty());

        ReflectionTestUtils.invokeMethod(
                customOAuth2UserService,
                "processOAuth2User",
                userRequest(),
                oAuth2User
        );

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertThat(savedUser.getEmail()).isEqualTo("jane@example.com");
        assertThat(savedUser.getFullName()).isEqualTo("Jane Doe");
        assertThat(savedUser.getProvider()).isEqualTo("GOOGLE");
        assertThat(savedUser.getProviderUserId()).isEqualTo("google-999");
        assertThat(savedUser.getRole()).isEqualTo(User.Role.STUDENT);
        assertThat(savedUser.isEnabled()).isTrue();
    }

    @Test
    void processOAuth2UserShouldThrowWhenEmailIsMissing() {
        OAuth2User oAuth2User = oauth2User(Map.of(
                "name", "Jane Doe",
                "sub", "google-999"
        ));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> ReflectionTestUtils.invokeMethod(
                        customOAuth2UserService,
                        "processOAuth2User",
                        userRequest(),
                        oAuth2User
                )
        );

        assertThat(exception.getMessage()).contains("Email not found from OAuth2 provider");
    }

    private OAuth2UserRequest userRequest() {
        ClientRegistration clientRegistration = ClientRegistration.withRegistrationId("google")
                .clientId("client-id")
                .clientSecret("client-secret")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("openid", "profile", "email")
                .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                .tokenUri("https://oauth2.googleapis.com/token")
                .userInfoUri("https://openidconnect.googleapis.com/v1/userinfo")
                .userNameAttributeName("sub")
                .clientName("Google")
                .build();

        OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER,
                "token-value",
                Instant.now(),
                Instant.now().plusSeconds(60)
        );

        return new OAuth2UserRequest(clientRegistration, accessToken);
    }

    private OAuth2User oauth2User(Map<String, Object> attributes) {
        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                "sub"
        );
    }
}
