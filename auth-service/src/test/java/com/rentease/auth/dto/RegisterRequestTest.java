package com.rentease.auth.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegisterRequestTest {

    @Test
    void shouldRoundTripFields() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Name");
        request.setEmail("mail@test.com");
        request.setPassword("secret");
        request.setRole("ADMIN");

        assertEquals("Name", request.getName());
        assertEquals("mail@test.com", request.getEmail());
        assertEquals("secret", request.getPassword());
        assertEquals("ADMIN", request.getRole());
    }
}
