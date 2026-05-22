package com.edulearn.gateway.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

class CorsConfigTest {

    private final CorsWebFilter corsWebFilter = new CorsConfig().corsWebFilter();

    @Test
    void corsFilterAllowsConfiguredOriginOnPreflightRequest() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.options("http://gateway.edulearn.local/api/v1/courses")
                .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, HttpMethod.GET.name())
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization, X-Auth-User-Id, X-Auth-Email")
                .build()
        );
        WebFilterChain chain = mock(WebFilterChain.class);

        corsWebFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getHeaders().getAccessControlAllowOrigin())
            .isEqualTo("http://localhost:5173");
        assertThat(exchange.getResponse().getHeaders().getAccessControlAllowCredentials()).isTrue();
        assertThat(exchange.getResponse().getHeaders().getAccessControlAllowMethods())
            .contains(HttpMethod.GET);
        assertThat(exchange.getResponse().getHeaders().getAccessControlAllowHeaders())
            .contains("Authorization", "X-Auth-User-Id", "X-Auth-Email");
        verify(chain, never()).filter(any());
    }

    @Test
    void corsFilterAddsExposeHeadersForActualRequest() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("http://gateway.edulearn.local/api/v1/courses")
                .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                .build()
        );
        WebFilterChain chain = mock(WebFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());

        corsWebFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getHeaders().getAccessControlAllowOrigin())
            .isEqualTo("http://localhost:3000");
        assertThat(exchange.getResponse().getHeaders().getAccessControlExposeHeaders())
            .containsExactlyInAnyOrder("Authorization", "X-Auth-User-Id", "X-Auth-User-Role");
        verify(chain).filter(exchange);
    }

    @Test
    void corsFilterRejectsDisallowedOrigin() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.options("http://gateway.edulearn.local/api/v1/courses")
                .header(HttpHeaders.ORIGIN, "http://malicious.example")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, HttpMethod.GET.name())
                .build()
        );
        WebFilterChain chain = mock(WebFilterChain.class);

        corsWebFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getHeaders().getAccessControlAllowOrigin()).isNull();
        assertThat(exchange.getResponse().getStatusCode()).isNotNull();
        verify(chain, never()).filter(any());
    }
}
