package com.rentease.booking.dto;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingResponseTest {

    @Test
    void shouldRoundTripFields() {
        BookingResponse response = new BookingResponse();
        response.setId(1L);
        response.setUserId(3L);
        response.setOwnerId(2L);
        response.setPropertyId(5L);
        response.setPropertyTitle("Sea View");
        response.setDate(LocalDate.of(2026, 4, 20));
        response.setStatus("PENDING");

        assertEquals(1L, response.getId());
        assertEquals(2L, response.getOwnerId());
        assertEquals("Sea View", response.getPropertyTitle());
        assertEquals("PENDING", response.getStatus());
    }
}
