package com.rentease.booking.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingStatusUpdateRequestTest {

    @Test
    void shouldRoundTripFields() {
        BookingStatusUpdateRequest request = new BookingStatusUpdateRequest();
        request.setStatus("CONFIRMED");

        assertEquals("CONFIRMED", request.getStatus());
    }
}
