package com.edulearn.auth.dto;

import com.edulearn.auth.entity.User;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class UserProfileResponse {
    private Integer userId;
    private String fullName;
    private String email;
    private User.Role role;
    private String provider;
    private Long mobile;
    private String bio;
    private String profilePicUrl;
    private boolean enabled;
    private LocalDateTime createdAt;
}