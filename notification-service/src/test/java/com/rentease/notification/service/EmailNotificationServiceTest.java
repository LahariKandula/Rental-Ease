package com.rentease.notification.service;

import com.rentease.notification.entity.NotificationMessage;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class EmailNotificationServiceTest {

    private EmailNotificationService emailNotificationService;
    private JavaMailSender mailSender;

    @BeforeEach
    void setUp() {
        emailNotificationService = new EmailNotificationService();
        mailSender = mock(JavaMailSender.class);
        ReflectionTestUtils.setField(emailNotificationService, "mailSender", mailSender);
        ReflectionTestUtils.setField(emailNotificationService, "fromAddress", "noreply@test.com");
    }

    @Test
    void shouldIgnoreInvalidDeliveryRecipients() {
        ReflectionTestUtils.setField(emailNotificationService, "emailEnabled", true);

        emailNotificationService.deliver(message("missing-email"));

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldSimulateDeliveryWhenEmailIsDisabled() {
        ReflectionTestUtils.setField(emailNotificationService, "emailEnabled", false);

        emailNotificationService.deliver(message("tenant@test.com"));

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldSendDeliveryWhenEmailIsEnabled() {
        ReflectionTestUtils.setField(emailNotificationService, "emailEnabled", true);

        emailNotificationService.deliver(message("tenant@test.com"));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldRejectInvalidTestEmailRecipient() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> emailNotificationService.sendTestEmail("bad-email"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void shouldRejectTestEmailWhenEmailIsDisabled() {
        ReflectionTestUtils.setField(emailNotificationService, "emailEnabled", false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> emailNotificationService.sendTestEmail("tenant@test.com"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }

    @Test
    void shouldSendTestEmailWhenReady() {
        ReflectionTestUtils.setField(emailNotificationService, "emailEnabled", true);

        String result = emailNotificationService.sendTestEmail("tenant@test.com");

        assertEquals("Test email sent to tenant@test.com", result);
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldRejectTestEmailWhenSenderIsMissing() {
        ReflectionTestUtils.setField(emailNotificationService, "emailEnabled", true);
        ReflectionTestUtils.setField(emailNotificationService, "mailSender", null);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> emailNotificationService.sendTestEmail("tenant@test.com"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }

    private NotificationMessage message(String recipient) {
        return new NotificationMessage(1L, "PAYMENT_SUCCESS", recipient, "done", LocalDateTime.now());
    }
}
