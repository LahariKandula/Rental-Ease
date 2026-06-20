package com.rentease.notification.repository;

import com.rentease.notification.entity.NotificationMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationRepositoryTest {

    @Test
    void shouldSaveAndFindNotifications() {
        NotificationRepository repository = new NotificationRepository();
        NotificationMessage message = new NotificationMessage();
        message.setType("INFO");
        message.setRecipient("user@test.com");
        message.setMessage("hello");

        NotificationMessage saved = repository.save(message);

        assertEquals(1, repository.findAll().size());
        assertEquals(1, repository.findByRecipient("user@test.com").size());
        assertEquals("INFO", saved.getType());
    }
}
