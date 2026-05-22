package com.edulearn.auth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userId;

    @NotBlank
    @Column(nullable = false)
    private String fullName;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    // Nullable when using OAuth (no password set)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // "LOCAL" for email/password, "GOOGLE" / "GITHUB" for OAuth
    @Column(nullable = false)
    @Builder.Default
    private String provider = "LOCAL";

    // OAuth provider's user id (stored for linking accounts)
    private String providerUserId;

    private Long mobile;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private String profilePicUrl;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    // Password reset fields
    private String resetToken;
    private LocalDateTime resetTokenExpiry;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── convenience enum ───────────────────────────────────────────────────
    public enum Role {
        STUDENT, INSTRUCTOR, ADMIN
    }
}