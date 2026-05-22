package com.edulearn.auth.dto;

import com.edulearn.auth.entity.User;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @Email(message = "Valid email is required")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotNull(message = "Role is required")
    private User.Role role;   // STUDENT or INSTRUCTOR (ADMIN created manually)

    private Long mobile;
    private String bio;

    @NotBlank(message = "Verification code is required")
    private String otp;
}