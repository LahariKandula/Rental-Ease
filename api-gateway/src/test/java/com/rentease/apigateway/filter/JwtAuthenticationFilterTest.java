package com.rentease.apigateway.filter;

import com.rentease.apigateway.config.RouteValidator;
import com.rentease.apigateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    @Test
    void shouldAllowOpenApiRequestsWithoutJwt() {
        JwtUtil jwtUtil = Mockito.mock(JwtUtil.class);
        GatewayFilterChain chain = Mockito.mock(GatewayFilterChain.class);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(new RouteValidator(), jwtUtil);
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/auth/login").build());

        when(chain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());

        filter.filter(exchange, chain).block();

        verify(chain).filter(any(ServerWebExchange.class));
        verify(jwtUtil, never()).parseClaims(any(String.class));
        assertNull(exchange.getResponse().getStatusCode());
    }

    @Test
    void shouldRejectProtectedRequestsWithoutBearerToken() {
        JwtUtil jwtUtil = Mockito.mock(JwtUtil.class);
        GatewayFilterChain chain = Mockito.mock(GatewayFilterChain.class);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(new RouteValidator(), jwtUtil);
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/users").build());

        filter.filter(exchange, chain).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(chain, never()).filter(any(ServerWebExchange.class));
    }

    @Test
    void shouldForwardIdentityHeadersWhenTokenIsValid() {
        JwtUtil jwtUtil = Mockito.mock(JwtUtil.class);
        Claims claims = Mockito.mock(Claims.class);
        GatewayFilterChain chain = Mockito.mock(GatewayFilterChain.class);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(new RouteValidator(), jwtUtil);
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/properties")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer test-token")
                        .build());

        when(jwtUtil.parseClaims("test-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("tenant@rentease.com");
        when(claims.get("userId")).thenReturn(7L);
        when(claims.get("role")).thenReturn("TENANT");
        when(chain.filter(any(ServerWebExchange.class))).thenAnswer(invocation -> {
            forwardedExchange.set(invocation.getArgument(0));
            return Mono.empty();
        });

        filter.filter(exchange, chain).block();

        assertTrue(forwardedExchange.get() != null);
        assertEquals("tenant@rentease.com",
                forwardedExchange.get().getRequest().getHeaders().getFirst("X-Auth-User"));
        assertEquals("7",
                forwardedExchange.get().getRequest().getHeaders().getFirst("X-Auth-User-Id"));
        assertEquals("TENANT",
                forwardedExchange.get().getRequest().getHeaders().getFirst("X-Auth-Role"));
    }
}
