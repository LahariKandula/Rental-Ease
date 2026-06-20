package com.rentease.user.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserProfileTest {

    @Test
    void shouldRoundTripFields() {
        UserProfile profile = new UserProfile();
        profile.setId(4L);
        profile.setName("Profile");
        profile.setEmail("profile@test.com");
        profile.setRole("ADMIN");

        assertEquals(4L, profile.getId());
        assertEquals("Profile", profile.getName());
        assertEquals("profile@test.com", profile.getEmail());
        assertEquals("ADMIN", profile.getRole());
    }
}
