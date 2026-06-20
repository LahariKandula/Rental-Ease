package com.rentease.property;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertyServiceApplicationTest {

    @Test
    void shouldBeSpringBootApplication() {
        assertTrue(PropertyServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
