package com.rentease.notification;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationServiceApplicationTest {

    @Test
    void shouldBeSpringBootApplication() {
        assertTrue(NotificationServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
