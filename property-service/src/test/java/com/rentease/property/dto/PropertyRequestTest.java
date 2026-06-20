package com.rentease.property.dto;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PropertyRequestTest {

    @Test
    void shouldRoundTripFields() {
        PropertyRequest request = new PropertyRequest();
        request.setTitle("Sea View");
        request.setLocation("Chennai");
        request.setPrice(BigDecimal.valueOf(25000));
        request.setOwnerId(2L);

        assertEquals("Sea View", request.getTitle());
        assertEquals("Chennai", request.getLocation());
        assertEquals(BigDecimal.valueOf(25000), request.getPrice());
        assertEquals(2L, request.getOwnerId());
    }
}
