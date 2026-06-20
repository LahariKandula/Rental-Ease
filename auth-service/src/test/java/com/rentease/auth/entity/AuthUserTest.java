package com.rentease.auth.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthUserTest {

    @Test
    void shouldRoundTripFields() {
        AuthUser user = new AuthUser();
        user.setId(3L);
        user.setName("User");
        user.setEmail("user@test.com");
        user.setPassword("encoded");
        user.setRole("TENANT");

        assertEquals(3L, user.getId());
        assertEquals("User", user.getName());
        assertEquals("user@test.com", user.getEmail());
        assertEquals("encoded", user.getPassword());
        assertEquals("TENANT", user.getRole());
    }
}
