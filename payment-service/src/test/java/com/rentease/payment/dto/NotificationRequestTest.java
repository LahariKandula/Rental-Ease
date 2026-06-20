package com.rentease.payment.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationRequestTest {

    @Test
    void shouldRoundTripFields() {
        NotificationRequest request = new NotificationRequest();
        request.setType("PAYMENT_SUCCESS");
        request.setRecipient("tenant@test.com");
        request.setMessage("done");

        assertEquals("PAYMENT_SUCCESS", request.getType());
        assertEquals("tenant@test.com", request.getRecipient());
        assertEquals("done", request.getMessage());
    }
}
