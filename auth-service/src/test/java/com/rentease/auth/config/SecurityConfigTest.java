package com.rentease.auth.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityConfigTest {

    @Test
    void shouldCreatePasswordEncoder() {
        SecurityConfig config = new SecurityConfig();

        assertNotNull(config.passwordEncoder());
        assertTrue(config.passwordEncoder().matches("123456", config.passwordEncoder().encode("123456")));
    }
}
