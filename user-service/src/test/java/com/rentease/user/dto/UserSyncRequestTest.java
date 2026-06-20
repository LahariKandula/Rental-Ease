package com.rentease.user.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserSyncRequestTest {

    @Test
    void shouldRoundTripFields() {
        UserSyncRequest request = new UserSyncRequest();
        request.setName("Sync User");
        request.setEmail("sync@test.com");
        request.setRole("OWNER");

        assertEquals("Sync User", request.getName());
        assertEquals("sync@test.com", request.getEmail());
        assertEquals("OWNER", request.getRole());
    }
}
