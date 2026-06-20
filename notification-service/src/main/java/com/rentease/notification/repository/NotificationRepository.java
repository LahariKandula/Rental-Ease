package com.rentease.notification.repository;

import com.rentease.notification.entity.NotificationMessage;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository {

    private final AtomicLong sequence = new AtomicLong(1);
    private final List<NotificationMessage> notifications = new CopyOnWriteArrayList<>();

    public NotificationMessage save(NotificationMessage message) {
        NotificationMessage saved = new NotificationMessage();
        saved.setId(sequence.getAndIncrement());
        saved.setType(message.getType());
        saved.setRecipient(message.getRecipient());
        saved.setMessage(message.getMessage());
        saved.setCreatedAt(LocalDateTime.now());
        notifications.add(saved);
        return saved;
    }

    public List<NotificationMessage> findAll() {
        return new ArrayList<>(notifications);
    }

    public List<NotificationMessage> findByRecipient(String recipient) {
        List<NotificationMessage> matches = new ArrayList<>();
        for (NotificationMessage notification : notifications) {
            if (recipient.equalsIgnoreCase(notification.getRecipient())) {
                matches.add(notification);
            }
        }
        return matches;
    }
}
