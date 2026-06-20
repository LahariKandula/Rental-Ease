package com.rentease.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceApplicationTest {

    @Test
    void shouldBeSpringBootApplication() {
        assertTrue(AuthServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
