package com.rentease.booking.entity;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingTest {

    @Test
    void shouldRoundTripFields() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setUserId(3L);
        booking.setOwnerId(2L);
        booking.setPropertyId(5L);
        booking.setPropertyTitle("Sea View");
        booking.setDate(LocalDate.of(2026, 4, 20));
        booking.setStatus("PENDING");

        assertEquals(1L, booking.getId());
        assertEquals(2L, booking.getOwnerId());
        assertEquals("Sea View", booking.getPropertyTitle());
        assertEquals("PENDING", booking.getStatus());
    }
}
