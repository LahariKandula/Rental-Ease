package com.rentease.booking.dto;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingRequestTest {

    @Test
    void shouldRoundTripFields() {
        BookingRequest request = new BookingRequest();
        request.setUserId(3L);
        request.setPropertyId(5L);
        request.setPropertyName("Sea View");
        request.setDate(LocalDate.of(2026, 4, 20));
        request.setStatus("PENDING");

        assertEquals(3L, request.getUserId());
        assertEquals(5L, request.getPropertyId());
        assertEquals("Sea View", request.getPropertyName());
        assertEquals("PENDING", request.getStatus());
    }
}
