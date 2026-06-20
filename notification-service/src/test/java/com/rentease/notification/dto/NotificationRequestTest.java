package com.rentease.notification.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationRequestTest {

    @Test
    void shouldRoundTripFields() {
        NotificationRequest request = new NotificationRequest();
        request.setType("INFO");
        request.setRecipient("user@test.com");
        request.setMessage("hello");

        assertEquals("INFO", request.getType());
        assertEquals("user@test.com", request.getRecipient());
        assertEquals("hello", request.getMessage());
    }
}
