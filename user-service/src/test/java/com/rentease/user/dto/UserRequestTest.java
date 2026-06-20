package com.rentease.user.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserRequestTest {

    @Test
    void shouldRoundTripFields() {
        UserRequest request = new UserRequest();
        request.setName("User");
        request.setEmail("user@test.com");
        request.setRole("TENANT");

        assertEquals("User", request.getName());
        assertEquals("user@test.com", request.getEmail());
        assertEquals("TENANT", request.getRole());
    }
}
