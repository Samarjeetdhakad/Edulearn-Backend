package com.edulearn.auth.service;

import com.edulearn.auth.dto.*;
import com.edulearn.auth.entity.User;

import java.util.List;

public interface AuthService {

    // ── Registration & Login ──────────────────────────────────────────────
    void sendOtp(String email);

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    void logout(String token);

    // ── Token Management ──────────────────────────────────────────────────
    boolean validateToken(String token);

    AuthResponse refreshToken(String refreshToken);

    // ── Profile ───────────────────────────────────────────────────────────
    UserProfileResponse getUserById(Integer userId);

    UserProfileResponse getUserByEmail(String email);

    UserProfileResponse updateProfile(Integer userId, UpdateProfileRequest request);

    void changePassword(Integer userId, ChangePasswordRequest request);

    // ── Admin Operations ──────────────────────────────────────────────────
    List<UserProfileResponse> getAllUsers();

    List<UserProfileResponse> getUsersByRole(User.Role role);

    List<UserProfileResponse> searchUsersByName(String name);

    void suspendUser(Integer userId);

    void deleteUser(Integer userId);

    // ── Password Reset ────────────────────────────────────────────────────
    void forgotPassword(String email);

    void resetPassword(String token, String newPassword);
}