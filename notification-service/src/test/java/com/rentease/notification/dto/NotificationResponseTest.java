package com.rentease.notification.dto;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationResponseTest {

    @Test
    void shouldRoundTripFields() {
        NotificationResponse response = new NotificationResponse();
        response.setId(1L);
        response.setType("INFO");
        response.setRecipient("user@test.com");
        response.setMessage("hello");
        response.setCreatedAt(LocalDateTime.now());

        assertEquals(1L, response.getId());
        assertEquals("INFO", response.getType());
        assertEquals("user@test.com", response.getRecipient());
        assertEquals("hello", response.getMessage());
    }
}
