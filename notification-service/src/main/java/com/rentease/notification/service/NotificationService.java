package com.rentease.notification.service;

import com.rentease.notification.dto.NotificationRequest;
import com.rentease.notification.dto.NotificationResponse;
import com.rentease.notification.entity.NotificationMessage;
import com.rentease.notification.repository.NotificationRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {

    private static final Logger LOGGER = Logger.getLogger(NotificationService.class.getName());

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationStreamService notificationStreamService;

    @Autowired
    private EmailNotificationService emailNotificationService;

    public NotificationResponse send(NotificationRequest request) {
        NotificationMessage message = new NotificationMessage();
        message.setType(request.getType());
        message.setRecipient(request.getRecipient());
        message.setMessage(request.getMessage());

        NotificationMessage saved = notificationRepository.save(message);
        NotificationResponse response = mapToResponse(saved);

        LOGGER.info("Notification sent -> type: " + saved.getType()
                + ", recipient: " + saved.getRecipient()
                + ", message: " + saved.getMessage());

        emailNotificationService.deliver(saved);
        notificationStreamService.publish(response);
        return response;
    }

    public List<NotificationResponse> getAll(String role) {
        requireAdmin(role);
        return mapMessages(notificationRepository.findAll());
    }

    public List<NotificationResponse> getByRecipient(String recipient) {
        return mapMessages(notificationRepository.findByRecipient(recipient));
    }

    public List<NotificationResponse> getByRecipientForAdmin(String recipient, String role) {
        requireAdmin(role);
        return getByRecipient(recipient);
    }

    public void requireAdmin(String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }

    private List<NotificationResponse> mapMessages(List<NotificationMessage> messages) {
        List<NotificationResponse> responses = new ArrayList<>();
        for (NotificationMessage message : messages) {
            responses.add(mapToResponse(message));
        }
        return responses;
    }

    private NotificationResponse mapToResponse(NotificationMessage message) {
        NotificationResponse response = new NotificationResponse();
        response.setId(message.getId());
        response.setType(message.getType());
        response.setRecipient(message.getRecipient());
        response.setMessage(message.getMessage());
        response.setCreatedAt(message.getCreatedAt());
        return response;
    }
}
