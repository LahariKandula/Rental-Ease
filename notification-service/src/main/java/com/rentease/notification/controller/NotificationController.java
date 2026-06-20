package com.rentease.notification.controller;

import com.rentease.notification.dto.ChatbotRequest;
import com.rentease.notification.dto.ChatbotResponse;
import com.rentease.notification.dto.NotificationRequest;
import com.rentease.notification.dto.NotificationResponse;
import com.rentease.notification.service.ChatbotService;
import com.rentease.notification.service.EmailNotificationService;
import com.rentease.notification.service.NotificationService;
import com.rentease.notification.service.NotificationStreamService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationStreamService notificationStreamService;

    @Autowired
    private EmailNotificationService emailNotificationService;

    @Autowired
    private ChatbotService chatbotService;

    @PostMapping
    public ResponseEntity<NotificationResponse> send(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationService.send(request));
    }

    @PostMapping("/test-email/{recipient}")
    public ResponseEntity<String> sendTestEmail(@PathVariable String recipient) {
        return ResponseEntity.ok(emailNotificationService.sendTestEmail(recipient));
    }

    @PostMapping("/chatbot")
    public ResponseEntity<ChatbotResponse> askChatbot(@Valid @RequestBody ChatbotRequest request) {
        return ResponseEntity.ok(chatbotService.answer(request));
    }

    @GetMapping("/test-email/{recipient}")
    public ResponseEntity<String> testEmailFromBrowser(@PathVariable String recipient) {
        return ResponseEntity.ok(emailNotificationService.sendTestEmail(recipient));
    }

    @GetMapping("/email-status")
    public ResponseEntity<Map<String, Object>> getEmailStatus() {
        return ResponseEntity.ok(emailNotificationService.status());
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAll(@RequestHeader("X-Auth-Role") String role) {
        return ResponseEntity.ok(notificationService.getAll(role));
    }

    @GetMapping("/my")
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(@RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.ok(notificationService.getByRecipient(email));
    }

    @GetMapping("/recipient/{recipient}")
    public ResponseEntity<List<NotificationResponse>> getByRecipient(@PathVariable String recipient,
                                                                     @RequestHeader("X-Auth-Role") String role) {
        return ResponseEntity.ok(notificationService.getByRecipientForAdmin(recipient, role));
    }

    @GetMapping(value = "/stream/my", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamMyNotifications(@RequestHeader("X-Auth-User") String email) {
        return notificationStreamService.subscribe(email);
    }

    @GetMapping(value = "/stream/all", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAllNotifications(@RequestHeader("X-Auth-Role") String role) {
        notificationService.requireAdmin(role);
        return notificationStreamService.subscribe("*");
    }
}
