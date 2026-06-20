package com.rentease.booking.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PropertyInfoResponseTest {

    @Test
    void shouldRoundTripFields() {
        PropertyInfoResponse response = new PropertyInfoResponse();
        response.setPropertyId(5L);
        response.setOwnerId(2L);
        response.setTitle("Sea View");
        response.setLocation("Chennai");

        assertEquals(5L, response.getPropertyId());
        assertEquals(2L, response.getOwnerId());
        assertEquals("Sea View", response.getTitle());
        assertEquals("Chennai", response.getLocation());
    }
}
