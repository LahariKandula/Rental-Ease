package com.rentease.notification.service;

import com.rentease.notification.dto.NotificationResponse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class NotificationStreamServiceTest {

    @Test
    void shouldSubscribeAndPublish() {
        NotificationStreamService service = new NotificationStreamService();
        SseEmitter emitter = service.subscribe("user@test.com");

        service.publish(new NotificationResponse(1L, "INFO", "user@test.com", "hello", LocalDateTime.now()));

        assertNotNull(emitter);
    }
}
