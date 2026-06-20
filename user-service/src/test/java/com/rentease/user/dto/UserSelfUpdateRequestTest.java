package com.rentease.user.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserSelfUpdateRequestTest {

    @Test
    void shouldRoundTripFields() {
        UserSelfUpdateRequest request = new UserSelfUpdateRequest();
        request.setName("Updated User");

        assertEquals("Updated User", request.getName());
    }
}
