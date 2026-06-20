package com.rentease.apigateway.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtUtilTest {

    @Test
    void shouldParseClaimsFromToken() {
        JwtUtil jwtUtil = new JwtUtil();
        String secret = "RenteaseJwtSecretKeyForSigning1234567890";
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", secret);

        String token = Jwts.builder()
                .subject("admin@rentease.com")
                .claim("userId", 1L)
                .claim("role", "ADMIN")
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        Claims claims = jwtUtil.parseClaims(token);

        assertEquals("admin@rentease.com", claims.getSubject());
        assertEquals(1, claims.get("userId", Integer.class));
        assertEquals("ADMIN", claims.get("role", String.class));
    }
}
