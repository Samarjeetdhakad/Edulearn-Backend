package com.edulearn.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

class RequestLoggingFilterTest {

    private static final String SECRET = "01234567890123456789012345678901";

    private RequestLoggingFilter filter;

    @BeforeEach
    void setUp() {
        filter = new RequestLoggingFilter();
        ReflectionTestUtils.setField(filter, "jwtSecret", SECRET);
    }

    @Test
    void publicGetRequestSkipsAuthentication() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/courses").build()
        );
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        doAnswer(invocation -> {
            ServerWebExchange downstreamExchange = invocation.getArgument(0);
            downstreamExchange.getResponse().setStatusCode(HttpStatus.OK);
            return Mono.empty();
        }).when(chain).filter(any(ServerWebExchange.class));

        filter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void optionsRequestIsAlwaysPublic() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.options("/api/v1/protected").build()
        );
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        doAnswer(invocation -> Mono.empty()).when(chain).filter(any(ServerWebExchange.class));

        filter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void swaggerAndActuatorPathsArePublic() {
        String[] paths = {"/v3/api-docs/course", "/swagger-ui/index.html", "/actuator/health"};
        for (String path : paths) {
            MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get(path).build());
            GatewayFilterChain chain = mock(GatewayFilterChain.class);
            doAnswer(invocation -> Mono.empty()).when(chain).filter(any(ServerWebExchange.class));
            filter.filter(exchange, chain).block();
            verify(chain).filter(exchange);
        }
    }

    @Test
    void fallbackPathIsPublic() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/fallback").build());
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        doAnswer(invocation -> Mono.empty()).when(chain).filter(any(ServerWebExchange.class));
        filter.filter(exchange, chain).block();
        verify(chain).filter(exchange);
    }

    @Test
    void protectedRequestWithoutAuthorizationReturnsUnauthorizedJson() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/protected").build()
        );
        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        filter.filter(exchange, chain).block();

        verify(chain, never()).filter(any(ServerWebExchange.class));
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getHeaders().getContentType().toString()).isEqualTo("application/json");
        assertThat(exchange.getResponse().getBodyAsString().block())
            .contains("Missing Authorization header")
            .contains("/api/v1/protected");
    }

    @Test
    void protectedRequestWithInvalidTokenReturnsUnauthorizedJson() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/protected")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                .build()
        );
        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        filter.filter(exchange, chain).block();

        verify(chain, never()).filter(any(ServerWebExchange.class));
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getBodyAsString().block()).contains("Invalid or expired token");
    }

    @Test
    void validBearerTokenAddsForwardedHeaders() {
        String token = createToken("77", "INSTRUCTOR", "teacher@edulearn.com");
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/protected")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build()
        );
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        ArgumentCaptor<ServerWebExchange> exchangeCaptor = ArgumentCaptor.forClass(ServerWebExchange.class);
        doAnswer(invocation -> {
            ServerWebExchange downstreamExchange = invocation.getArgument(0);
            downstreamExchange.getResponse().setStatusCode(HttpStatus.OK);
            return Mono.empty();
        }).when(chain).filter(exchangeCaptor.capture());

        filter.filter(exchange, chain).block();

        verify(chain).filter(any(ServerWebExchange.class));
        ServerWebExchange forwardedExchange = exchangeCaptor.getValue();
        assertThat(forwardedExchange.getRequest().getHeaders().getFirst("X-Auth-User-Id")).isEqualTo("77");
        assertThat(forwardedExchange.getRequest().getHeaders().getFirst("X-Auth-User-Role")).isEqualTo("INSTRUCTOR");
        assertThat(forwardedExchange.getRequest().getHeaders().getFirst("X-Auth-Email")).isEqualTo("teacher@edulearn.com");
    }

    @Test
    void nonGetCourseRequestStillRequiresAuthentication() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.post("/api/v1/courses").build()
        );
        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        filter.filter(exchange, chain).block();

        verify(chain, never()).filter(any(ServerWebExchange.class));
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void orderRunsAtHighestPrecedence() {
        assertThat(filter.getOrder()).isEqualTo(Ordered.HIGHEST_PRECEDENCE);
    }

    private String createToken(String userId, String role, String email) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
            .subject(userId)
            .claim("role", role)
            .claim("email", email)
            .signWith(key)
            .compact();
    }
}
