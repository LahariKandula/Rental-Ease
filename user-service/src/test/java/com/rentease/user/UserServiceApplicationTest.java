package com.rentease.user;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceApplicationTest {

    @Test
    void shouldBeSpringBootApplication() {
        assertTrue(UserServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
