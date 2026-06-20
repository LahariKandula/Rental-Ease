package com.rentease.auth.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoginRequestTest {

    @Test
    void shouldRoundTripFields() {
        LoginRequest request = new LoginRequest();
        request.setEmail("mail@test.com");
        request.setPassword("secret");

        assertEquals("mail@test.com", request.getEmail());
        assertEquals("secret", request.getPassword());
    }
}
