package com.rentease.notification.service;

import com.rentease.notification.dto.NotificationRequest;
import com.rentease.notification.dto.NotificationResponse;
import com.rentease.notification.entity.NotificationMessage;
import com.rentease.notification.repository.NotificationRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationStreamService notificationStreamService;

    @Mock
    private EmailNotificationService emailNotificationService;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void shouldSendAndPublishNotification() {
        NotificationRequest request = new NotificationRequest();
        request.setType("BOOKING_CREATED");
        request.setRecipient("tenant@test.com");
        request.setMessage("created");
        NotificationMessage saved = new NotificationMessage(1L, "BOOKING_CREATED", "tenant@test.com",
                "created", LocalDateTime.now());

        when(notificationRepository.save(any(NotificationMessage.class))).thenReturn(saved);

        NotificationResponse response = notificationService.send(request);

        assertEquals(1L, response.getId());
        verify(notificationStreamService).publish(any(NotificationResponse.class));
    }

    @Test
    void shouldReturnRecipientNotifications() {
        when(notificationRepository.findByRecipient("tenant@test.com")).thenReturn(List.of(
                new NotificationMessage(1L, "PAYMENT_SUCCESS", "tenant@test.com", "done", LocalDateTime.now())
        ));

        var responses = notificationService.getByRecipient("tenant@test.com");

        assertEquals(1, responses.size());
        assertEquals("PAYMENT_SUCCESS", responses.get(0).getType());
    }

    @Test
    void shouldRejectNonAdminListing() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> notificationService.getAll("TENANT"));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldReturnAllNotificationsForAdmin() {
        when(notificationRepository.findAll()).thenReturn(List.of(
                new NotificationMessage(1L, "BOOKING_CREATED", "tenant@test.com", "created", LocalDateTime.now()),
                new NotificationMessage(2L, "PAYMENT_SUCCESS", "owner@test.com", "paid", LocalDateTime.now())
        ));

        var responses = notificationService.getAll("ADMIN");

        assertEquals(2, responses.size());
        assertEquals("BOOKING_CREATED", responses.get(0).getType());
    }

    @Test
    void shouldReturnRecipientNotificationsForAdmin() {
        when(notificationRepository.findByRecipient("tenant@test.com")).thenReturn(List.of(
                new NotificationMessage(1L, "PAYMENT_SUCCESS", "tenant@test.com", "done", LocalDateTime.now())
        ));

        var responses = notificationService.getByRecipientForAdmin("tenant@test.com", "ADMIN");

        assertEquals(1, responses.size());
        assertEquals("tenant@test.com", responses.get(0).getRecipient());
    }

    @Test
    void shouldAllowAdminRoleHelper() {
        notificationService.requireAdmin("ADMIN");
    }
}
