package com.rentease.notification.controller;

import com.rentease.notification.dto.NotificationRequest;
import com.rentease.notification.dto.NotificationResponse;
import com.rentease.notification.service.EmailNotificationService;
import com.rentease.notification.service.NotificationService;
import com.rentease.notification.service.NotificationStreamService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private NotificationStreamService notificationStreamService;

    @Mock
    private EmailNotificationService emailNotificationService;

    @InjectMocks
    private NotificationController notificationController;

    @Test
    void shouldSendNotification() {
        NotificationRequest request = new NotificationRequest();
        NotificationResponse response = new NotificationResponse();
        response.setId(1L);

        when(notificationService.send(request)).thenReturn(response);

        var result = notificationController.send(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(1L, result.getBody().getId());
    }

    @Test
    void shouldReturnRecipientNotifications() {
        when(notificationService.getByRecipient("tenant@test.com")).thenReturn(List.of(new NotificationResponse()));

        var result = notificationController.getMyNotifications("tenant@test.com");

        assertEquals(1, result.getBody().size());
    }

    @Test
    void shouldSendTestEmail() {
        when(emailNotificationService.sendTestEmail("tenant@test.com")).thenReturn("Test email sent to tenant@test.com");

        var result = notificationController.sendTestEmail("tenant@test.com");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Test email sent to tenant@test.com", result.getBody());
    }

    @Test
    void shouldSendTestEmailFromBrowser() {
        when(emailNotificationService.sendTestEmail("tenant@test.com")).thenReturn("Test email sent to tenant@test.com");

        var result = notificationController.testEmailFromBrowser("tenant@test.com");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Test email sent to tenant@test.com", result.getBody());
    }

    @Test
    void shouldStreamAllNotificationsForAdmin() {
        SseEmitter emitter = new SseEmitter();
        when(notificationStreamService.subscribe("*")).thenReturn(emitter);

        var result = notificationController.streamAllNotifications("ADMIN");

        assertEquals(emitter, result);
        verify(notificationService).requireAdmin("ADMIN");
    }
}
