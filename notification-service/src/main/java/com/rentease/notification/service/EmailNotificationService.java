package com.rentease.notification.service;

import com.rentease.notification.entity.NotificationMessage;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmailNotificationService {

    private static final Logger LOGGER = Logger.getLogger(EmailNotificationService.class.getName());

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${notification.email.enabled:false}")
    private boolean emailEnabled;

    @Value("${notification.email.from:noreply@rentease.com}")
    private String fromAddress;

    @Value("${notification.email.max-attempts:3}")
    private int maxAttempts = 3;

    public void deliver(NotificationMessage message) {
        if (message.getRecipient() == null || message.getRecipient().isBlank()
                || !message.getRecipient().contains("@")) {
            return;
        }

        String subject = "RentEase: " + message.getType().replace('_', ' ');
        String body = message.getMessage();

        if (!emailEnabled || mailSender == null) {
            LOGGER.info("Email notification simulated -> to: " + message.getRecipient()
                    + ", subject: " + subject
                    + ", body: " + body);
            return;
        }

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                sendMail(message.getRecipient(), subject, body);
                LOGGER.info("Email notification sent -> to: " + message.getRecipient()
                        + ", subject: " + subject
                        + ", attempt: " + attempt);
                return;
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Email notification failed on attempt " + attempt + ": {0}", ex.getMessage());
            }
        }
    }

    public String sendTestEmail(String recipient) {
        if (recipient == null || recipient.isBlank() || !recipient.contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email address");
        }
        if (!emailEnabled) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Email is disabled. Set notification.email.enabled=true in notification-service application.properties");
        }
        if (mailSender == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Email sender is not ready. Check spring-boot-starter-mail and restart notification-service");
        }

        try {
            sendMail(recipient, "RentEase test email", "This is a RentEase test email. Email sending is working.");
            LOGGER.info("Test email sent -> to: " + recipient);
            return "Test email sent to " + recipient;
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Test email failed: {0}", ex.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Email failed: " + ex.getMessage());
        }
    }

    public Map<String, Object> status() {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("emailEnabled", emailEnabled);
        details.put("mailSenderReady", mailSender != null);
        details.put("fromAddress", fromAddress);
        details.put("maxAttempts", maxAttempts);
        details.put("ready", emailEnabled && mailSender != null);
        details.put("message", emailEnabled && mailSender != null
                ? "Email sender is ready. Use /notifications/test-email/{email} to send a test."
                : "Email sender is not ready. Check notification.email.enabled and spring.mail settings, then restart notification-service.");
        return details;
    }

    private void sendMail(String recipient, String subject, String body) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(fromAddress);
        mail.setTo(recipient);
        mail.setSubject(subject);
        mail.setText(body);
        mailSender.send(mail);
    }
}
