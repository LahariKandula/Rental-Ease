package com.rentease.notification.entity;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationMessageTest {

    @Test
    void shouldRoundTripFields() {
        NotificationMessage message = new NotificationMessage();
        message.setId(1L);
        message.setType("INFO");
        message.setRecipient("user@test.com");
        message.setMessage("hello");
        message.setCreatedAt(LocalDateTime.now());

        assertEquals(1L, message.getId());
        assertEquals("INFO", message.getType());
        assertEquals("user@test.com", message.getRecipient());
        assertEquals("hello", message.getMessage());
    }
}
