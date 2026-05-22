package com.edulearn.auth.config;

import com.edulearn.auth.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    @Test
    void generateAccessTokenShouldIncludeClaimsAndBeValid() {
        JwtUtil jwtUtil = jwtUtilWith(60_000L, 120_000L);
        User user = baseUser();

        String token = jwtUtil.generateAccessToken(user);

        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.extractUserId(token)).isEqualTo(user.getUserId());
        assertThat(jwtUtil.extractRole(token)).isEqualTo(user.getRole().name());
        assertThat(jwtUtil.extractEmail(token)).isEqualTo(user.getEmail());
        assertThat(jwtUtil.isTokenExpired(token)).isFalse();
    }

    @Test
    void generateRefreshTokenShouldBeValidAndContainUserId() {
        JwtUtil jwtUtil = jwtUtilWith(60_000L, 120_000L);
        User user = baseUser();

        String token = jwtUtil.generateRefreshToken(user);

        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.extractUserId(token)).isEqualTo(user.getUserId());
    }

    @Test
    void validateTokenShouldReturnFalseForMalformedToken() {
        JwtUtil jwtUtil = jwtUtilWith(60_000L, 120_000L);

        assertThat(jwtUtil.validateToken("bad-token")).isFalse();
    }

    @Test
    void isTokenExpiredShouldReturnTrueForExpiredToken() {
        JwtUtil jwtUtil = jwtUtilWith(-1_000L, -1_000L);
        User user = baseUser();

        String token = jwtUtil.generateAccessToken(user);

        assertThat(jwtUtil.isTokenExpired(token)).isTrue();
        assertThat(jwtUtil.validateToken(token)).isFalse();
    }

    private JwtUtil jwtUtilWith(long expirationMs, long refreshExpirationMs) {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", "12345678901234567890123456789012");
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", expirationMs);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpirationMs", refreshExpirationMs);
        return jwtUtil;
    }

    private User baseUser() {
        return User.builder()
                .userId(1)
                .fullName("John Doe")
                .email("john@example.com")
                .role(User.Role.STUDENT)
                .build();
    }
}
