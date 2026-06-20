package com.rentease.payment.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentStatusUpdateRequestTest {

    @Test
    void shouldRoundTripFields() {
        PaymentStatusUpdateRequest request = new PaymentStatusUpdateRequest();
        request.setProviderReference("ref");

        assertEquals("ref", request.getProviderReference());
    }
}
