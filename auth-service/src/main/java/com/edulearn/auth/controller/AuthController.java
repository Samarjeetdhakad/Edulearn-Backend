package com.edulearn.auth.controller;

import com.edulearn.auth.dto.*;
import com.edulearn.auth.entity.User;
import com.edulearn.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")

@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	// ── Public endpoints ──────────────────────────────────────────────────
	@PostMapping("/send-otp")
	public ResponseEntity<Map<String, String>> sendOtp(@RequestBody Map<String, String> body) {
		String email = body.get("email");
		if (email == null || email.isBlank()) {
			return ResponseEntity.badRequest().body(Map.of("message", "Email is required"));
		}
		authService.sendOtp(email);
		return ResponseEntity.ok(Map.of("message", "Verification code sent to your email."));
	}

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
		AuthResponse response = authService.register(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		AuthResponse response = authService.login(request);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(@RequestBody Map<String, String> body) {
		String refreshToken = body.get("refreshToken");
		if (refreshToken == null || refreshToken.isBlank()) {
			return ResponseEntity.badRequest().build();
		}
		return ResponseEntity.ok(authService.refreshToken(refreshToken));
	}

	// ── Protected endpoints ───────────────────────────────────────────────

	@PostMapping("/logout")
	public ResponseEntity<Map<String, String>> logout(@RequestHeader("Authorization") String authHeader) {
		String token = authHeader.replace("Bearer ", "");
		authService.logout(token);
		return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
	}

	@GetMapping("/profile/{userId}")
	public ResponseEntity<UserProfileResponse> getProfile(@PathVariable Integer userId) {
		return ResponseEntity.ok(authService.getUserById(userId));
	}

	@PutMapping("/profile/{userId}")
	public ResponseEntity<UserProfileResponse> updateProfile(@PathVariable Integer userId,
			@RequestBody UpdateProfileRequest request) {
		return ResponseEntity.ok(authService.updateProfile(userId, request));
	}

	@PutMapping("/password/{userId}")
	public ResponseEntity<Map<String, String>> changePassword(@PathVariable Integer userId,
			@Valid @RequestBody ChangePasswordRequest request) {
		authService.changePassword(userId, request);
		return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
	}

	@DeleteMapping("/delete/{userId}")
	public ResponseEntity<Map<String, String>> deleteOwnAccount(@PathVariable Integer userId) {
		authService.deleteUser(userId);
		return ResponseEntity.ok(Map.of("message", "Account deleted"));
	}

	// ── Token validation (used internally by other services if needed) ────

	@GetMapping("/validate")
	public ResponseEntity<Map<String, Boolean>> validate(@RequestParam String token) {
		boolean valid = authService.validateToken(token);
		return ResponseEntity.ok(Map.of("valid", valid));
	}

	// ── User lookup by email (used by other microservices) ────────────────

	@GetMapping("/user/email")
	public ResponseEntity<UserProfileResponse> getByEmail(@RequestParam String email) {
		return ResponseEntity.ok(authService.getUserByEmail(email));
	}

	// ── Admin endpoints ───────────────────────────────────────────────────

	@GetMapping("/users")
	public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
		return ResponseEntity.ok(authService.getAllUsers());
	}

	@GetMapping("/users/role/{role}")
	public ResponseEntity<List<UserProfileResponse>> getUsersByRole(@PathVariable User.Role role) {
		return ResponseEntity.ok(authService.getUsersByRole(role));
	}

	@GetMapping("/users/search")
	public ResponseEntity<List<UserProfileResponse>> searchUsers(@RequestParam String name) {
		return ResponseEntity.ok(authService.searchUsersByName(name));
	}

	@PutMapping("/users/{userId}/suspend")
	public ResponseEntity<Map<String, String>> suspendUser(@PathVariable Integer userId) {
		authService.suspendUser(userId);
		return ResponseEntity.ok(Map.of("message", "User suspended"));
	}

	@DeleteMapping("/users/{userId}")
	public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Integer userId) {
		authService.deleteUser(userId);
		return ResponseEntity.ok(Map.of("message", "User deleted"));
	}

	// ── Password Reset (public) ───────────────────────────────────────────

	@PostMapping("/forgot-password")
	public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> body) {
		String email = body.get("email");
		if (email == null || email.isBlank()) {
			return ResponseEntity.badRequest().body(Map.of("message", "Email is required"));
		}
		authService.forgotPassword(email);
		return ResponseEntity.ok(Map.of("message", "If that email is registered, a reset link has been sent."));
	}

	@PostMapping("/reset-password")
	public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> body) {
		String token = body.get("token");
		String newPassword = body.get("newPassword");
		if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank()) {
			return ResponseEntity.badRequest().body(Map.of("message", "Token and new password are required"));
		}
		authService.resetPassword(token, newPassword);
		return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
	}
}