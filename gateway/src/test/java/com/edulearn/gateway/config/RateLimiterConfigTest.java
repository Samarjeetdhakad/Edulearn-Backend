package com.edulearn.gateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;

class RateLimiterConfigTest {

    private final RateLimiterConfig config = new RateLimiterConfig();

    @Test
    void defaultRateLimiterUsesExpectedBurstConfiguration() {
        RedisRateLimiter rateLimiter = config.defaultRateLimiter();
        RedisRateLimiter.Config defaultConfig =
            (RedisRateLimiter.Config) ReflectionTestUtils.getField(rateLimiter, "defaultConfig");

        assertThat(defaultConfig).isNotNull();
        assertThat(defaultConfig.getReplenishRate()).isEqualTo(20);
        assertThat(defaultConfig.getBurstCapacity()).isEqualTo(40);
        assertThat(defaultConfig.getRequestedTokens()).isEqualTo(1);
    }

    @Test
    void authRateLimiterUsesExpectedBurstConfiguration() {
        RedisRateLimiter rateLimiter = config.authRateLimiter();
        RedisRateLimiter.Config defaultConfig =
            (RedisRateLimiter.Config) ReflectionTestUtils.getField(rateLimiter, "defaultConfig");

        assertThat(defaultConfig).isNotNull();
        assertThat(defaultConfig.getReplenishRate()).isEqualTo(5);
        assertThat(defaultConfig.getBurstCapacity()).isEqualTo(10);
        assertThat(defaultConfig.getRequestedTokens()).isEqualTo(1);
    }

    @Test
    void userKeyResolverUsesUserIdHeaderWhenPresent() {
        KeyResolver keyResolver = config.userKeyResolver();
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/courses")
                .header("X-Auth-User-Id", "42")
                .build()
        );

        assertThat(keyResolver.resolve(exchange).block()).isEqualTo("user:42");
    }

    @Test
    void userKeyResolverFallsBackToRemoteIp() {
        KeyResolver keyResolver = config.userKeyResolver();
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/courses")
                .remoteAddress(new InetSocketAddress("192.168.10.24", 8080))
                .build()
        );

        assertThat(keyResolver.resolve(exchange).block()).isEqualTo("ip:192.168.10.24");
    }

    @Test
    void userKeyResolverUsesUnknownWhenRemoteAddressIsMissing() {
        KeyResolver keyResolver = config.userKeyResolver();
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/courses").build()
        );

        assertThat(keyResolver.resolve(exchange).block()).isEqualTo("ip:unknown");
    }
}
