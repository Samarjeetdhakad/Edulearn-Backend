package com.edulearn.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Single combined filter that handles two responsibilities:
 *
 *  1. REQUEST LOGGING  – logs every incoming request (method, URI, user)
 *                        and the outgoing response (status, duration).
 *
 *  2. JWT AUTHENTICATION – for protected paths it reads the Bearer token
 *                          from the Authorization header, validates it,
 *                          and forwards the user details (id, role, email)
 *                          as X-Auth-* headers to downstream services.
 *                          Public paths are allowed through without a token.
 *
 * Why GlobalFilter instead of GatewayFilterFactory?
 *   A GlobalFilter runs automatically on EVERY request – no need to list
 *   it in application.yml per-route. This keeps the config clean and
 *   ensures nothing is accidentally left unprotected.
 */
@Slf4j
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    @Value("${edulearn.jwt.secret}")
    private String jwtSecret;

    // Paths that do NOT need a JWT token.
    // GET on /api/v1/courses and /api/v1/lessons/preview are also public (checked below).
    private static final List<String> PUBLIC_PATHS = List.of(
        "/api/v1/auth/register",
        "/api/v1/auth/send-otp",
        "/api/v1/auth/login",
        "/api/v1/auth/refresh",
        "/api/v1/auth/forgot-password",
        "/api/v1/auth/reset-password",
        "/api/v1/courses",
        "/api/v1/lessons",
        "/api/v1/certificates",
        "/actuator/health",
        "/fallback"
    );

    // -------------------------------------------------------------------------
    // Main filter method – runs for every request
    // -------------------------------------------------------------------------
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        long   startTime = System.currentTimeMillis();
        String method    = request.getMethod().name();
        String uri       = request.getURI().toString();
        String path      = request.getURI().getPath();

        // ── STEP 1: Log the incoming request ──────────────────────────────────
        String userId = request.getHeaders().getFirst("X-Auth-User-Id");
        log.info("[EduLearn-Gateway] --> {} {} | user={}",
                 method, uri, userId != null ? userId : "anonymous");

        // ── STEP 2: JWT Authentication check ─────────────────────────────────
        if (isPublicPath(path, method)) {
            // Public path – skip auth, just pass through and log the response
            return chain.filter(exchange).then(logResponse(exchange, method, uri, startTime));
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("[EduLearn-Gateway] Missing Authorization header for path: {}", path);
            return unauthorizedResponse(exchange, "Missing Authorization header");
        }

        String token = authHeader.substring(7); // strip "Bearer "

        try {
            Claims claims = validateToken(token);

            String claimUserId = claims.getSubject();
            String role        = claims.get("role", String.class);
            String email       = claims.get("email", String.class);

            // Attach user info as headers so downstream services can read them
            ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-Auth-User-Id",   claimUserId != null ? claimUserId : "")
                .header("X-Auth-User-Role", role        != null ? role        : "")
                .header("X-Auth-Email",     email       != null ? email       : "")
                .build();

            log.info("[EduLearn-Gateway] JWT OK | user={} role={} path={}", claimUserId, role, path);

            ServerWebExchange mutatedExchange = exchange.mutate().request(mutatedRequest).build();
            return chain.filter(mutatedExchange).then(logResponse(mutatedExchange, method, uri, startTime));

        } catch (JwtException e) {
            log.warn("[EduLearn-Gateway] Invalid JWT for path {}: {}", path, e.getMessage());
            return unauthorizedResponse(exchange, "Invalid or expired token");
        }
    }

    // ── Run at highest priority so logging + auth happen before everything else ──
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    // -------------------------------------------------------------------------
    // Helper: log the response after the downstream call completes
    // -------------------------------------------------------------------------
    private Mono<Void> logResponse(ServerWebExchange exchange, String method, String uri, long startTime) {
        return Mono.fromRunnable(() -> {
            ServerHttpResponse response = exchange.getResponse();
            long duration = System.currentTimeMillis() - startTime;
            log.info("[EduLearn-Gateway] <-- {} {} -> {} in {}ms",
                     method, uri, response.getStatusCode(), duration);
        });
    }

    // -------------------------------------------------------------------------
    // Helper: parse and verify the JWT, returns its claims
    // -------------------------------------------------------------------------
    private Claims validateToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    // -------------------------------------------------------------------------
    // Helper: decide if a path is public (no token required)
    // -------------------------------------------------------------------------
    private boolean isPublicPath(String path, String method) {
        // Always allow OPTIONS for CORS pre-flight
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        // Whitelist Swagger and API Docs globally across all microservice prefixes
        if (path.contains("/v3/api-docs") || path.contains("/swagger-ui") || path.contains("/webjars")) {
            return true;
        }

        for (String publicPath : PUBLIC_PATHS) {
            if (path.startsWith(publicPath)) {
                // Courses and lessons are public for GET (details/listing)
                if (publicPath.equals("/api/v1/courses") || publicPath.equals("/api/v1/lessons")) {
                    return "GET".equalsIgnoreCase(method);
                }
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Helper: write a 401 JSON response
    // -------------------------------------------------------------------------
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");
        String body = String.format(
            "{\"error\": \"Unauthorized\", \"message\": \"%s\", \"path\": \"%s\"}",
            message, exchange.getRequest().getURI().getPath()
        );
        var buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
