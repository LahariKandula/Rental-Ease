package com.rentease.booking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingServiceApplicationTest {

    @Test
    void shouldBeSpringBootApplication() {
        assertTrue(BookingServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
