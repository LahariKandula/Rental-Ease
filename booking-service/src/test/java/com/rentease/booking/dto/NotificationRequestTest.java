package com.rentease.booking.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationRequestTest {

    @Test
    void shouldRoundTripFields() {
        NotificationRequest request = new NotificationRequest();
        request.setType("BOOKING_CREATED");
        request.setRecipient("tenant@test.com");
        request.setMessage("created");

        assertEquals("BOOKING_CREATED", request.getType());
        assertEquals("tenant@test.com", request.getRecipient());
        assertEquals("created", request.getMessage());
    }
}
