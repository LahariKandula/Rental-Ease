package com.rentease.payment.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentRequestTest {

    @Test
    void shouldRoundTripFields() {
        PaymentRequest request = new PaymentRequest();
        request.setUserId(3L);
        request.setBookingId(5L);
        request.setPaymentMethod("UPI");
        request.setStatus("INITIATED");

        assertEquals(3L, request.getUserId());
        assertEquals(5L, request.getBookingId());
        assertEquals("UPI", request.getPaymentMethod());
        assertEquals("INITIATED", request.getStatus());
    }
}
