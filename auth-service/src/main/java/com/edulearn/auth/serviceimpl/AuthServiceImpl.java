package com.edulearn.auth.serviceimpl;

import com.edulearn.auth.config.JwtUtil;
import com.edulearn.auth.dto.*;
import com.edulearn.auth.entity.User;
import com.edulearn.auth.repository.UserRepository;
import com.edulearn.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final org.springframework.web.client.RestTemplate restTemplate;
    private final org.springframework.data.redis.core.StringRedisTemplate redisTemplate;

    private static final String NOTIFICATION_SERVICE_URL =
            "http://notification-service:8089/v1/notifications/send-email";

    private static final String OTP_PREFIX = "otp:";


    // ── Register ──────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        System.out.println("DEBUG: Registration request received for email: " + request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        if (request.getRole() == User.Role.ADMIN) {
            throw new IllegalArgumentException("Admin registration is disabled. Use standard login.");
        }

        // 1. Verify OTP
        String storedOtp = redisTemplate.opsForValue().get(OTP_PREFIX + request.getEmail());
        if (storedOtp == null) {
            throw new IllegalArgumentException("OTP expired or not requested. Please send OTP first.");
        }
        if (!storedOtp.equals(request.getOtp())) {
            throw new BadCredentialsException("Invalid verification code.");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .mobile(request.getMobile())
                .bio(request.getBio())
                .provider("LOCAL")
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {} [{}]", user.getEmail(), user.getRole());

        // 2. Clear OTP after success
        redisTemplate.delete(OTP_PREFIX + request.getEmail());

        // Send Welcome Email
        sendEmail(user.getEmail(), 
                 "Welcome to EduLearn!", 
                 "Hello " + user.getFullName() + ",\n\nYour account has been successfully created. Welcome to our learning platform!");

        return buildAuthResponse(user);
    }

    @Override
    public void sendOtp(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered.");
        }

        // Generate 6-digit OTP
        String otp = String.format("%06d", new java.util.Random().nextInt(1000000));
        
        // Store in Redis for 10 minutes
        redisTemplate.opsForValue().set(OTP_PREFIX + email, otp, 10, java.util.concurrent.TimeUnit.MINUTES);
        
        log.info("Generated OTP for {}: {}", email, otp);

        // Send Email
        String body = "Your EduLearn verification code is: " + otp + "\n\n"
                    + "This code will expire in 10 minutes.\n"
                    + "If you did not request this code, please ignore this email.";
        
        sendEmail(email, "EduLearn – Verification Code", body);
    }

    // ── Login ─────────────────────────────────────────────────────────────

    @Override
    public AuthResponse login(LoginRequest request) {
        System.out.println("DEBUG: Login request received for email: " + request.getEmail());
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Account is suspended");
        }

        if (user.getPasswordHash() == null ||
                !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        log.info("User logged in: {}", user.getEmail());

        // Send Login Notification Email
        sendEmail(user.getEmail(), 
                 "Recent Login Detected", 
                 "Hello " + user.getFullName() + ",\n\nYour EduLearn account was just accessed. If this wasn't you, please change your password immediately.");

        return buildAuthResponse(user);
    }

    // ── Email Helper ──────────────────────────────────────────────────────
    private void sendEmail(String to, String subject, String body) {
        try {
            java.util.Map<String, String> emailRequest = new java.util.HashMap<>();
            emailRequest.put("toEmail", to);
            emailRequest.put("subject", subject);
            emailRequest.put("body",    body);

            restTemplate.postForEntity(NOTIFICATION_SERVICE_URL, emailRequest, String.class);
            log.info("Email request sent to notification-service for: {}", to);
        } catch (Exception e) {
            log.error("Failed to trigger email for {}: {}", to, e.getMessage());
            // We don't throw exception here to avoid breaking the main auth flow
        }
    }

    // ── Logout ────────────────────────────────────────────────────────────

    @Override
    public void logout(String token) {
        // Stateless JWT — token is invalidated client-side by deleting it.
        // For production, maintain a token blacklist in Redis here.
        log.info("User logged out (token discarded client-side)");
    }

    // ── Token ─────────────────────────────────────────────────────────────

    @Override
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        Integer userId = jwtUtil.extractUserId(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        return buildAuthResponse(user);
    }

    // ── Profile ───────────────────────────────────────────────────────────

    @Override
    public UserProfileResponse getUserById(Integer userId) {
        User user = findUserOrThrow(userId);
        return toProfileResponse(user);
    }

    @Override
    public UserProfileResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        return toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(Integer userId, UpdateProfileRequest request) {
        User user = findUserOrThrow(userId);

        if (request.getFullName()    != null) user.setFullName(request.getFullName());
        if (request.getBio()         != null) user.setBio(request.getBio());
        if (request.getMobile()      != null) user.setMobile(request.getMobile());
        if (request.getProfilePicUrl() != null) user.setProfilePicUrl(request.getProfilePicUrl());

        return toProfileResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(Integer userId, ChangePasswordRequest request) {
        User user = findUserOrThrow(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("Password changed for user: {}", userId);
    }

    // ── Admin Operations ──────────────────────────────────────────────────

    @Override
    public List<UserProfileResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toProfileResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserProfileResponse> getUsersByRole(User.Role role) {
        return userRepository.findAllByRole(role).stream()
                .map(this::toProfileResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserProfileResponse> searchUsersByName(String name) {
        return userRepository.findByFullNameContainingIgnoreCase(name).stream()
                .map(this::toProfileResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void suspendUser(Integer userId) {
        User user = findUserOrThrow(userId);
        if (user.getRole() == User.Role.ADMIN) {
            throw new IllegalArgumentException("System Administrators cannot be suspended.");
        }
        user.setEnabled(!user.isEnabled()); // Toggle behavior
        userRepository.save(user);
        log.info("User status updated for: {}", userId);
    }

    @Override
    @Transactional
    public void deleteUser(Integer userId) {
        User user = findUserOrThrow(userId);
        if (user.getRole() == User.Role.ADMIN) {
            throw new IllegalArgumentException("System Administrators cannot be deleted.");
        }
        userRepository.deleteById(userId);
        log.info("User deleted: {}", userId);
    }

    // ── Forgot Password ───────────────────────────────────────────────

    @Override
    @Transactional
    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElse(null);
        // Security: do not reveal if email exists or not
        if (user == null) {
            log.warn("Forgot password requested for non-existent email: {}", email);
            return;
        }

        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
        userRepository.save(user);

        // The frontend reset link — update domain if deploying
        String resetLink = "http://localhost:3000/reset-password?token=" + token;

        String body = "Dear " + user.getFullName() + ",\n\n"
                + "We received a request to reset your EduLearn password.\n\n"
                + "Click the link below to reset your password (expires in 30 minutes):\n\n"
                + resetLink + "\n\n"
                + "If you did not request a password reset, please ignore this email.\n\n"
                + "Best Regards,\nEduLearn Team";

        sendEmail(user.getEmail(), "EduLearn – Password Reset Request", body);
        log.info("Password reset link sent to: {}", email);
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired password reset link."));

        if (user.getResetTokenExpiry() == null
                || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Password reset link has expired. Please request a new one.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        sendEmail(user.getEmail(), "EduLearn – Password Changed Successfully",
                "Dear " + user.getFullName() + ",\n\n"
                + "Your EduLearn password has been changed successfully.\n\n"
                + "If you did not make this change, please contact support immediately.\n\n"
                + "Best Regards,\nEduLearn Team");

        log.info("Password reset successfully for user: {}", user.getEmail());
    }

    // ── Private Helpers ───────────────────────────────────────────────────

    private User findUserOrThrow(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    private AuthResponse buildAuthResponse(User user) {
        return AuthResponse.builder()
                .accessToken(jwtUtil.generateAccessToken(user))
                .refreshToken(jwtUtil.generateRefreshToken(user))
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    private UserProfileResponse toProfileResponse(User user) {
        return UserProfileResponse.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .provider(user.getProvider())
                .mobile(user.getMobile())
                .bio(user.getBio())
                .profilePicUrl(user.getProfilePicUrl())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
