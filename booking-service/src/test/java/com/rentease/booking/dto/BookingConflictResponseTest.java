package com.rentease.booking.dto;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingConflictResponseTest {

    @Test
    void shouldRoundTripFields() {
        BookingConflictResponse response = new BookingConflictResponse();
        response.setPropertyId(5L);
        response.setDate(LocalDate.of(2026, 4, 20));
        response.setAvailable(true);

        assertEquals(5L, response.getPropertyId());
        assertTrue(response.isAvailable());
    }
}
