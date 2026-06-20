package com.rentease.property.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PropertyAvailabilityResponseTest {

    @Test
    void shouldRoundTripFields() {
        PropertyAvailabilityResponse response = new PropertyAvailabilityResponse();
        response.setPropertyId(1L);
        response.setOwnerId(2L);
        response.setTitle("Sea View");
        response.setLocation("Chennai");
        response.setBooked(true);
        response.setCurrentBookingId(4L);
        response.setBookedByUserId(3L);

        assertEquals(1L, response.getPropertyId());
        assertEquals(2L, response.getOwnerId());
        assertEquals("Sea View", response.getTitle());
        assertEquals("Chennai", response.getLocation());
        assertEquals(true, response.isBooked());
        assertEquals(4L, response.getCurrentBookingId());
        assertEquals(3L, response.getBookedByUserId());
    }
}
