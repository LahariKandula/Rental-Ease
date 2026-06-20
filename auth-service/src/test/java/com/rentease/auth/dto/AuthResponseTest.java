package com.rentease.auth.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthResponseTest {

    @Test
    void shouldRoundTripFields() {
        AuthResponse response = new AuthResponse();
        response.setUserId(1L);
        response.setToken("token");
        response.setEmail("mail@test.com");
        response.setRole("ADMIN");
        response.setMessage("ok");

        assertEquals(1L, response.getUserId());
        assertEquals("token", response.getToken());
        assertEquals("mail@test.com", response.getEmail());
        assertEquals("ADMIN", response.getRole());
        assertEquals("ok", response.getMessage());
    }
}
