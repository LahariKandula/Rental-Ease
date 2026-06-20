package com.rentease.property.dto;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PropertyResponseTest {

    @Test
    void shouldRoundTripFields() {
        PropertyResponse response = new PropertyResponse();
        response.setId(1L);
        response.setTitle("Sea View");
        response.setLocation("Chennai");
        response.setPrice(BigDecimal.valueOf(25000));
        response.setOwnerId(2L);
        response.setBooked(true);
        response.setCurrentBookingId(7L);
        response.setBookedByUserId(3L);

        assertEquals(1L, response.getId());
        assertEquals("Sea View", response.getTitle());
        assertEquals("Chennai", response.getLocation());
        assertEquals(2L, response.getOwnerId());
        assertEquals(true, response.isBooked());
        assertEquals(7L, response.getCurrentBookingId());
        assertEquals(3L, response.getBookedByUserId());
    }
}
