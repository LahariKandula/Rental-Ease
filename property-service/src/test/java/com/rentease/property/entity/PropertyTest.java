package com.rentease.property.entity;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PropertyTest {

    @Test
    void shouldRoundTripFields() {
        Property property = new Property();
        property.setId(1L);
        property.setTitle("Sea View");
        property.setLocation("Chennai");
        property.setPrice(BigDecimal.valueOf(25000));
        property.setOwnerId(2L);
        property.setBooked(true);
        property.setCurrentBookingId(8L);
        property.setBookedByUserId(3L);

        assertEquals(1L, property.getId());
        assertEquals("Sea View", property.getTitle());
        assertEquals("Chennai", property.getLocation());
        assertEquals(2L, property.getOwnerId());
        assertEquals(true, property.isBooked());
        assertEquals(8L, property.getCurrentBookingId());
        assertEquals(3L, property.getBookedByUserId());
    }
}
