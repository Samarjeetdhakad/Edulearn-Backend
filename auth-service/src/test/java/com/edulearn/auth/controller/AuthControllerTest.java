package com.edulearn.auth.controller;

import com.edulearn.auth.config.GlobalExceptionHandler;
import com.edulearn.auth.dto.AuthResponse;
import com.edulearn.auth.dto.ChangePasswordRequest;
import com.edulearn.auth.dto.LoginRequest;
import com.edulearn.auth.dto.RegisterRequest;
import com.edulearn.auth.dto.UpdateProfileRequest;
import com.edulearn.auth.dto.UserProfileResponse;
import com.edulearn.auth.entity.User;
import com.edulearn.auth.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private AuthService authService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthController(authService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void registerShouldReturnCreatedResponse() throws Exception {
        RegisterRequest request = validRegisterRequest();

        AuthResponse response = AuthResponse.builder()
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .userId(1)
                .fullName("John Doe")
                .email("john@example.com")
                .role(User.Role.STUDENT)
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void registerShouldReturnConflictWhenServiceRejectsRequest() throws Exception {
        RegisterRequest request = validRegisterRequest();

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Email already registered: john@example.com"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered: john@example.com"));
    }

    @Test
    void registerShouldReturnConflictWhenAdminSelfRegistrationIsRejected() throws Exception {
        RegisterRequest request = validRegisterRequest();
        request.setEmail("admin@example.com");
        request.setRole(User.Role.ADMIN);

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Admin registration is disabled. Use standard login."));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Admin registration is disabled. Use standard login."));
    }

    @Test
    void registerShouldReturnBadRequestForInvalidPayload() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("");
        request.setEmail("not-an-email");
        request.setPassword("short");
        request.setRole(null);
        request.setOtp("");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details.fullName").value("Full name is required"))
                .andExpect(jsonPath("$.details.email").value("Valid email is required"))
                .andExpect(jsonPath("$.details.password").value("Password must be at least 8 characters"))
                .andExpect(jsonPath("$.details.role").value("Role is required"))
                .andExpect(jsonPath("$.details.otp").value("Verification code is required"));

        verify(authService, never()).register(any(RegisterRequest.class));
    }

    @Test
    void sendOtpShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(post("/api/v1/auth/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "john@example.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Verification code sent to your email."));

        verify(authService).sendOtp("john@example.com");
    }

    @Test
    void sendOtpShouldReturnBadRequestWhenEmailMissing() throws Exception {
        mockMvc.perform(post("/api/v1/auth/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", " "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email is required"));

        verify(authService, never()).sendOtp(any());
    }

    @Test
    void loginShouldReturnAuthResponse() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("password123");

        AuthResponse response = AuthResponse.builder()
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .userId(1)
                .fullName("John Doe")
                .email("john@example.com")
                .role(User.Role.STUDENT)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.userId").value(1));
    }

    @Test
    void loginShouldReturnBadRequestForInvalidPayload() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("not-an-email");
        request.setPassword("");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details.email").value("Valid email is required"))
                .andExpect(jsonPath("$.details.password").value("Password is required"));

        verify(authService, never()).login(any(LoginRequest.class));
    }

    @Test
    void refreshShouldReturnBadRequestWhenTokenIsMissing() throws Exception {
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", " "))))
                .andExpect(status().isBadRequest());

        verify(authService, never()).refreshToken(any());
    }

    @Test
    void refreshShouldReturnAuthResponseForValidToken() throws Exception {
        AuthResponse response = AuthResponse.builder()
                .accessToken("new-access-token")
                .refreshToken("new-refresh-token")
                .userId(1)
                .email("john@example.com")
                .build();

        when(authService.refreshToken("refresh-token")).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", "refresh-token"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.refreshToken").value("new-refresh-token"));
    }

    @Test
    void logoutShouldStripBearerPrefixAndReturnMessage() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer sample-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out successfully"));

        verify(authService).logout("sample-token");
    }

    @Test
    void getProfileShouldReturnUserProfile() throws Exception {
        UserProfileResponse response = UserProfileResponse.builder()
                .userId(1)
                .fullName("John Doe")
                .email("john@example.com")
                .role(User.Role.STUDENT)
                .provider("LOCAL")
                .enabled(true)
                .build();

        when(authService.getUserById(1)).thenReturn(response);

        mockMvc.perform(get("/api/v1/auth/profile/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.provider").value("LOCAL"));
    }

    @Test
    void updateProfileShouldReturnUpdatedProfile() throws Exception {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("Updated Name");

        UserProfileResponse response = UserProfileResponse.builder()
                .userId(1)
                .fullName("Updated Name")
                .email("john@example.com")
                .role(User.Role.STUDENT)
                .enabled(true)
                .build();

        when(authService.updateProfile(eq(1), any(UpdateProfileRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/auth/profile/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Updated Name"));
    }

    @Test
    void changePasswordShouldReturnUnauthorizedWhenCurrentPasswordIsWrong() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrong-password");
        request.setNewPassword("newPassword123");

        doThrow(new BadCredentialsException("Current password is incorrect"))
                .when(authService).changePassword(eq(1), any(ChangePasswordRequest.class));

        mockMvc.perform(put("/api/v1/auth/password/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Current password is incorrect"));
    }

    @Test
    void changePasswordShouldReturnSuccessMessage() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("password123");
        request.setNewPassword("newPassword123");

        mockMvc.perform(put("/api/v1/auth/password/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password updated successfully"));
    }

    @Test
    void deleteOwnAccountShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(delete("/api/v1/auth/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account deleted"));

        verify(authService).deleteUser(1);
    }

    @Test
    void validateShouldReturnBooleanResult() throws Exception {
        when(authService.validateToken("token")).thenReturn(true);

        mockMvc.perform(get("/api/v1/auth/validate").param("token", "token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));
    }

    @Test
    void getByEmailShouldReturnUserProfile() throws Exception {
        UserProfileResponse response = UserProfileResponse.builder()
                .userId(1)
                .email("john@example.com")
                .fullName("John Doe")
                .role(User.Role.STUDENT)
                .enabled(true)
                .build();

        when(authService.getUserByEmail("john@example.com")).thenReturn(response);

        mockMvc.perform(get("/api/v1/auth/user/email").param("email", "john@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void getAllUsersShouldReturnUserList() throws Exception {
        UserProfileResponse response = UserProfileResponse.builder()
                .userId(1)
                .email("john@example.com")
                .build();

        when(authService.getAllUsers()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/auth/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("john@example.com"));
    }

    @Test
    void getUsersByRoleShouldReturnFilteredUsers() throws Exception {
        UserProfileResponse response = UserProfileResponse.builder()
                .userId(2)
                .email("teacher@example.com")
                .role(User.Role.INSTRUCTOR)
                .build();

        when(authService.getUsersByRole(User.Role.INSTRUCTOR)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/auth/users/role/INSTRUCTOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("INSTRUCTOR"));
    }

    @Test
    void searchUsersShouldReturnMatchingUsers() throws Exception {
        UserProfileResponse response = UserProfileResponse.builder()
                .userId(1)
                .fullName("John Doe")
                .build();

        when(authService.searchUsersByName("john")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/auth/users/search").param("name", "john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("John Doe"));
    }

    @Test
    void suspendUserShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(put("/api/v1/auth/users/1/suspend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User suspended"));

        verify(authService).suspendUser(1);
    }

    @Test
    void deleteUserShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(delete("/api/v1/auth/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted"));

        verify(authService).deleteUser(1);
    }

    @Test
    void forgotPasswordShouldReturnBadRequestWhenEmailIsMissing() throws Exception {
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", " "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email is required"));
    }

    @Test
    void forgotPasswordShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "john@example.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("If that email is registered, a reset link has been sent."));

        verify(authService).forgotPassword("john@example.com");
    }

    @Test
    void resetPasswordShouldReturnBadRequestWhenTokenOrPasswordMissing() throws Exception {
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", " ", "newPassword", ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Token and new password are required"));
    }

    @Test
    void resetPasswordShouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", "token-123", "newPassword", "new-password"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset successfully"));

        verify(authService).resetPassword("token-123", "new-password");
    }

    private RegisterRequest validRegisterRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("John Doe");
        request.setEmail("john@example.com");
        request.setPassword("password123");
        request.setRole(User.Role.STUDENT);
        request.setMobile(9876543210L);
        request.setBio("New learner");
        request.setOtp("123456");
        return request;
    }
}
