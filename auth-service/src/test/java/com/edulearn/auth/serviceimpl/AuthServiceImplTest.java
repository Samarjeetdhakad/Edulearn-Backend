package com.edulearn.auth.serviceimpl;

import com.edulearn.auth.config.JwtUtil;
import com.edulearn.auth.dto.AuthResponse;
import com.edulearn.auth.dto.ChangePasswordRequest;
import com.edulearn.auth.dto.LoginRequest;
import com.edulearn.auth.dto.RegisterRequest;
import com.edulearn.auth.dto.UpdateProfileRequest;
import com.edulearn.auth.dto.UserProfileResponse;
import com.edulearn.auth.entity.User;
import com.edulearn.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.ResponseEntity;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void registerShouldSaveUserAndReturnTokens() {
        RegisterRequest request = validRegisterRequest();
        request.setMobile(9876543210L);
        request.setBio("New learner");

        User savedUser = baseUser();
        savedUser.setUserId(1);
        savedUser.setFullName(request.getFullName());
        savedUser.setEmail(request.getEmail());
        savedUser.setRole(request.getRole());
        savedUser.setMobile(request.getMobile());
        savedUser.setBio(request.getBio());
        savedUser.setPasswordHash("encoded-password");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(valueOperations.get("otp:" + request.getEmail())).thenReturn(request.getOtp());
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateAccessToken(savedUser)).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(savedUser)).thenReturn("refresh-token");
        when(restTemplate.postForEntity(any(String.class), any(), eq(String.class)))
                .thenReturn(ResponseEntity.ok("sent"));

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User persistedUser = userCaptor.getValue();

        assertThat(persistedUser.getFullName()).isEqualTo("John Doe");
        assertThat(persistedUser.getEmail()).isEqualTo("john@example.com");
        assertThat(persistedUser.getPasswordHash()).isEqualTo("encoded-password");
        assertThat(persistedUser.getRole()).isEqualTo(User.Role.STUDENT);
        assertThat(persistedUser.getProvider()).isEqualTo("LOCAL");
        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
        assertThat(response.getUserId()).isEqualTo(1);
        assertThat(response.getEmail()).isEqualTo("john@example.com");
        verify(restTemplate).postForEntity(contains("/send-email"), any(Map.class), eq(String.class));
        verify(redisTemplate).delete("otp:" + request.getEmail());
    }

    @Test
    void registerShouldThrowWhenEmailAlreadyExists() {
        RegisterRequest request = validRegisterRequest();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertThat(exception.getMessage()).contains("Email already registered");
        verify(valueOperations, never()).get(any(String.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerShouldThrowWhenAdminRegistrationIsRequested() {
        RegisterRequest request = validRegisterRequest();
        request.setEmail("admin@example.com");
        request.setRole(User.Role.ADMIN);

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertThat(exception.getMessage()).isEqualTo("Admin registration is disabled. Use standard login.");
        verify(valueOperations, never()).get(any(String.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerShouldThrowWhenOtpWasNotRequestedOrExpired() {
        RegisterRequest request = validRegisterRequest();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(valueOperations.get("otp:" + request.getEmail())).thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertThat(exception.getMessage()).isEqualTo("OTP expired or not requested. Please send OTP first.");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerShouldThrowWhenOtpDoesNotMatch() {
        RegisterRequest request = validRegisterRequest();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(valueOperations.get("otp:" + request.getEmail())).thenReturn("000000");

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.register(request)
        );

        assertThat(exception.getMessage()).isEqualTo("Invalid verification code.");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void sendOtpShouldStoreOtpInRedisAndSendEmail() {
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(restTemplate.postForEntity(any(String.class), any(), eq(String.class)))
                .thenReturn(ResponseEntity.ok("sent"));

        authService.sendOtp("john@example.com");

        verify(valueOperations).set(eq("otp:john@example.com"), any(String.class), eq(10L), eq(java.util.concurrent.TimeUnit.MINUTES));
        verify(restTemplate).postForEntity(contains("/send-email"), any(Map.class), eq(String.class));
    }

    @Test
    void sendOtpShouldThrowWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.sendOtp("john@example.com")
        );

        assertThat(exception.getMessage()).isEqualTo("Email already registered.");
        verify(valueOperations, never()).set(any(String.class), any(String.class), anyLong(), any());
    }

    @Test
    void loginShouldReturnAuthResponseWhenCredentialsAreValid() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("password123");

        User user = baseUser();
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPasswordHash())).thenReturn(true);
        when(jwtUtil.generateAccessToken(user)).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(user)).thenReturn("refresh-token");
        when(restTemplate.postForEntity(any(String.class), any(), eq(String.class)))
                .thenReturn(ResponseEntity.ok("sent"));

        AuthResponse response = authService.login(request);

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
        assertThat(response.getEmail()).isEqualTo(user.getEmail());
        assertThat(response.getRole()).isEqualTo(user.getRole());
        verify(restTemplate).postForEntity(contains("/send-email"), any(Map.class), eq(String.class));
    }

    @Test
    void loginShouldThrowWhenUserDoesNotExist() {
        LoginRequest request = new LoginRequest();
        request.setEmail("missing@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        assertThat(exception.getMessage()).isEqualTo("Invalid email or password");
    }

    @Test
    void loginShouldThrowWhenUserIsDisabled() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("password123");

        User user = baseUser();
        user.setEnabled(false);

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        assertThat(exception.getMessage()).isEqualTo("Account is suspended");
    }

    @Test
    void loginShouldThrowWhenPasswordDoesNotMatch() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("wrong-password");

        User user = baseUser();
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPasswordHash())).thenReturn(false);

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        assertThat(exception.getMessage()).isEqualTo("Invalid email or password");
    }

    @Test
    void loginShouldThrowWhenPasswordHashIsMissing() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("password123");

        User user = baseUser();
        user.setPasswordHash(null);
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        assertThat(exception.getMessage()).isEqualTo("Invalid email or password");
    }

    @Test
    void refreshTokenShouldReturnNewTokensForValidRefreshToken() {
        User user = baseUser();
        String refreshToken = "valid-refresh-token";

        when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtil.extractUserId(refreshToken)).thenReturn(user.getUserId());
        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));
        when(jwtUtil.generateAccessToken(user)).thenReturn("new-access-token");
        when(jwtUtil.generateRefreshToken(user)).thenReturn("new-refresh-token");

        AuthResponse response = authService.refreshToken(refreshToken);

        assertThat(response.getAccessToken()).isEqualTo("new-access-token");
        assertThat(response.getRefreshToken()).isEqualTo("new-refresh-token");
        assertThat(response.getUserId()).isEqualTo(user.getUserId());
    }

    @Test
    void refreshTokenShouldThrowWhenTokenIsInvalid() {
        when(jwtUtil.validateToken("bad-token")).thenReturn(false);

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.refreshToken("bad-token")
        );

        assertThat(exception.getMessage()).isEqualTo("Invalid or expired refresh token");
        verify(userRepository, never()).findById(any());
    }

    @Test
    void refreshTokenShouldThrowWhenUserDoesNotExist() {
        when(jwtUtil.validateToken("valid-token")).thenReturn(true);
        when(jwtUtil.extractUserId("valid-token")).thenReturn(99);
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.refreshToken("valid-token")
        );

        assertThat(exception.getMessage()).isEqualTo("User not found");
    }

    @Test
    void validateTokenShouldDelegateToJwtUtil() {
        when(jwtUtil.validateToken("token")).thenReturn(true);

        boolean valid = authService.validateToken("token");

        assertThat(valid).isTrue();
        verify(jwtUtil).validateToken("token");
    }

    @Test
    void getUserByIdShouldMapUserToProfileResponse() {
        User user = baseUser();
        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));

        UserProfileResponse response = authService.getUserById(user.getUserId());

        assertThat(response.getUserId()).isEqualTo(user.getUserId());
        assertThat(response.getEmail()).isEqualTo(user.getEmail());
        assertThat(response.getFullName()).isEqualTo(user.getFullName());
    }

    @Test
    void getUserByEmailShouldMapUserToProfileResponse() {
        User user = baseUser();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        UserProfileResponse response = authService.getUserByEmail(user.getEmail());

        assertThat(response.getUserId()).isEqualTo(user.getUserId());
        assertThat(response.getEmail()).isEqualTo(user.getEmail());
        assertThat(response.getProvider()).isEqualTo(user.getProvider());
        assertThat(response.isEnabled()).isTrue();
    }

    @Test
    void updateProfileShouldOnlyUpdateProvidedFields() {
        User user = baseUser();
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("Updated Name");
        request.setProfilePicUrl("https://cdn.example.com/pic.png");

        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileResponse response = authService.updateProfile(user.getUserId(), request);

        assertThat(response.getFullName()).isEqualTo("Updated Name");
        assertThat(response.getProfilePicUrl()).isEqualTo("https://cdn.example.com/pic.png");
        assertThat(response.getBio()).isEqualTo(user.getBio());
        assertThat(response.getMobile()).isEqualTo(user.getMobile());
    }

    @Test
    void updateProfileShouldThrowWhenUserDoesNotExist() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        when(userRepository.findById(99)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> authService.updateProfile(99, request));

        assertThat(exception.getMessage()).isEqualTo("User not found with id: 99");
    }

    @Test
    void changePasswordShouldEncodeAndPersistNewPassword() {
        User user = baseUser();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("password123");
        request.setNewPassword("newPassword123");

        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())).thenReturn(true);
        when(passwordEncoder.encode(request.getNewPassword())).thenReturn("new-encoded-password");

        authService.changePassword(user.getUserId(), request);

        assertThat(user.getPasswordHash()).isEqualTo("new-encoded-password");
        verify(userRepository).save(user);
    }

    @Test
    void changePasswordShouldThrowWhenUserDoesNotExist() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        when(userRepository.findById(99)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> authService.changePassword(99, request));

        assertThat(exception.getMessage()).isEqualTo("User not found with id: 99");
    }

    @Test
    void changePasswordShouldThrowWhenCurrentPasswordIsWrong() {
        User user = baseUser();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrong-password");
        request.setNewPassword("newPassword123");

        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())).thenReturn(false);

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.changePassword(user.getUserId(), request)
        );

        assertThat(exception.getMessage()).isEqualTo("Current password is incorrect");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getAllUsersShouldReturnMappedProfiles() {
        User secondUser = baseUser();
        secondUser.setUserId(2);
        secondUser.setEmail("jane@example.com");
        secondUser.setFullName("Jane Doe");
        secondUser.setRole(User.Role.INSTRUCTOR);

        when(userRepository.findAll()).thenReturn(List.of(baseUser(), secondUser));

        List<UserProfileResponse> responses = authService.getAllUsers();

        assertThat(responses).hasSize(2);
        assertThat(responses).extracting(UserProfileResponse::getEmail)
                .containsExactly("john@example.com", "jane@example.com");
    }

    @Test
    void getUsersByRoleShouldReturnMappedProfiles() {
        User instructor = baseUser();
        instructor.setRole(User.Role.INSTRUCTOR);
        instructor.setEmail("instructor@example.com");

        when(userRepository.findAllByRole(User.Role.INSTRUCTOR)).thenReturn(List.of(instructor));

        List<UserProfileResponse> responses = authService.getUsersByRole(User.Role.INSTRUCTOR);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getRole()).isEqualTo(User.Role.INSTRUCTOR);
        assertThat(responses.get(0).getEmail()).isEqualTo("instructor@example.com");
    }

    @Test
    void searchUsersByNameShouldReturnMappedProfiles() {
        when(userRepository.findByFullNameContainingIgnoreCase("john")).thenReturn(List.of(baseUser()));

        List<UserProfileResponse> responses = authService.searchUsersByName("john");

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getFullName()).isEqualTo("John Doe");
    }

    @Test
    void searchUsersByNameShouldReturnEmptyListWhenNoMatchesFound() {
        when(userRepository.findByFullNameContainingIgnoreCase("missing")).thenReturn(List.of());
        List<UserProfileResponse> responses = authService.searchUsersByName("missing");
        assertThat(responses).isEmpty();
    }

    @Test
    void suspendUserShouldDisableUserAndSaveIt() {
        User user = baseUser();
        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));

        authService.suspendUser(user.getUserId());

        assertThat(user.isEnabled()).isFalse();
        verify(userRepository).save(user);
    }

    @Test
    void suspendUserShouldThrowForAdmin() {
        User user = baseUser();
        user.setRole(User.Role.ADMIN);
        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.suspendUser(user.getUserId())
        );

        assertThat(exception.getMessage()).isEqualTo("System Administrators cannot be suspended.");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void suspendUserShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> authService.suspendUser(99));
    }

    @Test
    void deleteUserShouldDeleteExistingUserById() {
        User user = baseUser();
        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));

        authService.deleteUser(user.getUserId());

        verify(userRepository).deleteById(eq(user.getUserId()));
    }

    @Test
    void deleteUserShouldThrowForAdmin() {
        User user = baseUser();
        user.setRole(User.Role.ADMIN);
        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.deleteUser(user.getUserId())
        );

        assertThat(exception.getMessage()).isEqualTo("System Administrators cannot be deleted.");
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void forgotPasswordShouldReturnSilentlyWhenEmailDoesNotExist() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        authService.forgotPassword("missing@example.com");

        verify(userRepository, never()).save(any(User.class));
        verify(restTemplate, never()).postForEntity(any(String.class), any(), eq(String.class));
    }

    @Test
    void forgotPasswordShouldSetResetTokenAndSendEmail() {
        User user = baseUser();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(restTemplate.postForEntity(any(String.class), any(), eq(String.class)))
                .thenReturn(ResponseEntity.ok("sent"));

        authService.forgotPassword(user.getEmail());

        assertThat(user.getResetToken()).isNotBlank();
        assertThat(user.getResetTokenExpiry()).isAfter(LocalDateTime.now().plusMinutes(29));
        verify(userRepository).save(user);
        verify(restTemplate).postForEntity(contains("/send-email"), any(Map.class), eq(String.class));
    }

    @Test
    void resetPasswordShouldThrowWhenTokenDoesNotExist() {
        when(userRepository.findByResetToken("bad-token")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.resetPassword("bad-token", "new-password")
        );

        assertThat(exception.getMessage()).isEqualTo("Invalid or expired password reset link.");
    }

    @Test
    void resetPasswordShouldThrowWhenTokenHasExpired() {
        User user = baseUser();
        user.setResetToken("expired-token");
        user.setResetTokenExpiry(LocalDateTime.now().minusMinutes(1));
        when(userRepository.findByResetToken("expired-token")).thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.resetPassword("expired-token", "new-password")
        );

        assertThat(exception.getMessage()).isEqualTo("Password reset link has expired. Please request a new one.");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void resetPasswordShouldUpdatePasswordClearResetFieldsAndSendEmail() {
        User user = baseUser();
        user.setResetToken("valid-token");
        user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(10));
        when(userRepository.findByResetToken("valid-token")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("new-password")).thenReturn("new-encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(restTemplate.postForEntity(any(String.class), any(), eq(String.class)))
                .thenReturn(ResponseEntity.ok("sent"));

        authService.resetPassword("valid-token", "new-password");

        assertThat(user.getPasswordHash()).isEqualTo("new-encoded-password");
        assertThat(user.getResetToken()).isNull();
        assertThat(user.getResetTokenExpiry()).isNull();
        verify(userRepository).save(user);
        verify(restTemplate).postForEntity(contains("/send-email"), any(Map.class), eq(String.class));
    }

    @Test
    void registerShouldStillSucceedWhenEmailNotificationFails() {
        RegisterRequest request = validRegisterRequest();

        User savedUser = baseUser();
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(valueOperations.get("otp:" + request.getEmail())).thenReturn(request.getOtp());
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateAccessToken(savedUser)).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(savedUser)).thenReturn("refresh-token");
        doThrow(new RuntimeException("notification down"))
                .when(restTemplate).postForEntity(any(String.class), any(), eq(String.class));

        AuthResponse response = authService.register(request);

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
        verify(redisTemplate).delete("otp:" + request.getEmail());
    }

    @Test
    void logout_shouldLogInformation() {
        assertDoesNotThrow(() -> authService.logout("some-token"));
    }

    @Test
    void resetPassword_shouldThrowWhenExpiryIsNull() {
        User user = baseUser();
        user.setResetToken("valid-token");
        user.setResetTokenExpiry(null); // NULL EXPIRY
        when(userRepository.findByResetToken("valid-token")).thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.resetPassword("valid-token", "new-password")
        );

        assertThat(exception.getMessage()).isEqualTo("Password reset link has expired. Please request a new one.");
    }

    @Test
    void deleteUser_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> authService.deleteUser(99));
    }

    @Test
    void forgotPassword_shouldLogWarningWhenEmailDoesNotExist() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());
        authService.forgotPassword("nonexistent@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUserByEmail_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> authService.getUserByEmail("missing@example.com"));
    }

    private User baseUser() {
        return User.builder()
                .userId(1)
                .fullName("John Doe")
                .email("john@example.com")
                .passwordHash("encoded-password")
                .role(User.Role.STUDENT)
                .provider("LOCAL")
                .mobile(9876543210L)
                .bio("Existing bio")
                .enabled(true)
                .build();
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
