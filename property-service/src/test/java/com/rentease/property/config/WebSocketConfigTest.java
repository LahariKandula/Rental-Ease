package com.rentease.property.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;

import static org.junit.jupiter.api.Assertions.assertTrue;

class WebSocketConfigTest {

    @Test
    void shouldEnableWebSocketMessageBroker() {
        assertTrue(WebSocketConfig.class.isAnnotationPresent(EnableWebSocketMessageBroker.class));
    }
}
