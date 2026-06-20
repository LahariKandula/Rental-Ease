package com.rentease.auth.security;

import com.rentease.auth.entity.AuthUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtServiceTest {

    @Test
    void shouldGenerateTokenWithUserIdAndRoleClaims() {
        JwtService jwtService = new JwtService();
        String secret = "RenteaseJwtSecretKeyForSigning1234567890";
        ReflectionTestUtils.setField(jwtService, "jwtSecret", secret);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 60000L);

        AuthUser user = new AuthUser(5L, "Tenant", "tenant@rentease.com", "encoded", "TENANT");

        String token = jwtService.generateToken(user);
        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals("tenant@rentease.com", claims.getSubject());
        assertEquals(5, claims.get("userId", Integer.class));
        assertEquals("TENANT", claims.get("role", String.class));
    }
}
