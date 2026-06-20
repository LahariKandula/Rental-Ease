package com.rentease.payment.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentTest {

    @Test
    void shouldRoundTripFields() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setUserId(3L);
        payment.setOwnerId(7L);
        payment.setPayerEmail("tenant@test.com");
        payment.setBookingId(5L);
        payment.setPropertyId(9L);
        payment.setPropertyTitle("Sea View");
        payment.setAmount(BigDecimal.valueOf(25000));
        payment.setCurrency("INR");
        payment.setGatewayProvider("SIMULATION");
        payment.setPaymentMethod("UPI");
        payment.setStatus("SUCCESS");
        payment.setTransactionId("REN-1");
        payment.setProviderReference("ref");
        payment.setCheckoutUrl("url");
        payment.setClientSecret("secret");
        payment.setNextPaymentDueAt(LocalDateTime.now().plusMonths(1));
        payment.setDueReminderSent(true);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        assertEquals(1L, payment.getId());
        assertEquals(7L, payment.getOwnerId());
        assertEquals("tenant@test.com", payment.getPayerEmail());
        assertEquals(9L, payment.getPropertyId());
        assertEquals("Sea View", payment.getPropertyTitle());
        assertEquals("SUCCESS", payment.getStatus());
        assertEquals("REN-1", payment.getTransactionId());
        assertEquals(true, payment.isDueReminderSent());
    }
}
