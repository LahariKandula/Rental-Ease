package com.rentease.booking.dto;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingCalendarResponseTest {

    @Test
    void shouldRoundTripFields() {
        BookingCalendarResponse response = new BookingCalendarResponse();
        response.setBookingId(1L);
        response.setPropertyId(5L);
        response.setDate(LocalDate.of(2026, 4, 20));
        response.setStatus("PENDING");

        assertEquals(1L, response.getBookingId());
        assertEquals(5L, response.getPropertyId());
        assertEquals("PENDING", response.getStatus());
    }
}
