package com.rentease.user.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserResponseTest {

    @Test
    void shouldRoundTripFields() {
        UserResponse response = new UserResponse();
        response.setId(1L);
        response.setName("User");
        response.setEmail("user@test.com");
        response.setRole("TENANT");

        assertEquals(1L, response.getId());
        assertEquals("User", response.getName());
        assertEquals("user@test.com", response.getEmail());
        assertEquals("TENANT", response.getRole());
    }
}
