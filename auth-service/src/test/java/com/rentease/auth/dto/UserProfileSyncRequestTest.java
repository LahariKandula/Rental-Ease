package com.rentease.auth.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserProfileSyncRequestTest {

    @Test
    void shouldRoundTripFields() {
        UserProfileSyncRequest request = new UserProfileSyncRequest();
        request.setName("User");
        request.setEmail("user@test.com");
        request.setRole("TENANT");

        assertEquals("User", request.getName());
        assertEquals("user@test.com", request.getEmail());
        assertEquals("TENANT", request.getRole());
    }
}
