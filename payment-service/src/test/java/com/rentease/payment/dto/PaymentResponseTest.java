package com.rentease.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentResponseTest {

    @Test
    void shouldRoundTripFields() {
        PaymentResponse response = new PaymentResponse();
        response.setId(1L);
        response.setUserId(3L);
        response.setOwnerId(7L);
        response.setPayerEmail("tenant@test.com");
        response.setBookingId(5L);
        response.setPropertyId(9L);
        response.setPropertyTitle("Sea View");
        response.setAmount(BigDecimal.valueOf(25000));
        response.setCurrency("INR");
        response.setGatewayProvider("SIMULATION");
        response.setPaymentMethod("UPI");
        response.setStatus("SUCCESS");
        response.setTransactionId("REN-1");
        response.setProviderReference("ref");
        response.setCheckoutUrl("url");
        response.setClientSecret("secret");
        response.setNextPaymentDueAt(LocalDateTime.now().plusMonths(1));
        response.setCreatedAt(LocalDateTime.now());
        response.setUpdatedAt(LocalDateTime.now());

        assertEquals(1L, response.getId());
        assertEquals(7L, response.getOwnerId());
        assertEquals("tenant@test.com", response.getPayerEmail());
        assertEquals(9L, response.getPropertyId());
        assertEquals("Sea View", response.getPropertyTitle());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("REN-1", response.getTransactionId());
    }
}
