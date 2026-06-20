package com.rentease.notification.service;

import com.rentease.notification.dto.ChatbotRequest;
import com.rentease.notification.dto.ChatbotResponse;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ChatbotService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${chatbot.ai.enabled:false}")
    private boolean aiEnabled;

    @Value("${chatbot.ai.url:}")
    private String aiUrl;

    @Value("${chatbot.ai.api-key:}")
    private String apiKey;

    public ChatbotResponse answer(ChatbotRequest request) {
        String answer = aiEnabled && aiUrl != null && !aiUrl.isBlank()
                ? askConfiguredAi(request)
                : ruleBasedAnswer(request.getMessage());

        ChatbotResponse response = new ChatbotResponse();
        response.setAnswer(answer);
        response.setSource(aiEnabled && aiUrl != null && !aiUrl.isBlank() ? "AI_SERVICE" : "RENTEASE_FAQ");
        response.setAnsweredAt(LocalDateTime.now());
        return response;
    }

    private String askConfiguredAi(ChatbotRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (apiKey != null && !apiKey.isBlank()) {
                headers.setBearerAuth(apiKey);
            }

            Map<String, String> body = new LinkedHashMap<>();
            body.put("message", request.getMessage());
            body.put("context", request.getContext());
            Map response = restTemplate.postForObject(aiUrl, new HttpEntity<>(body, headers), Map.class);
            Object answer = response == null ? null : response.get("answer");
            return answer == null ? ruleBasedAnswer(request.getMessage()) : String.valueOf(answer);
        } catch (Exception ignored) {
            return ruleBasedAnswer(request.getMessage());
        }
    }

    private String ruleBasedAnswer(String message) {
        String normalized = message == null ? "" : message.toLowerCase();
        if (normalized.contains("email") || normalized.contains("gmail") || normalized.contains("mail")) {
            return "Email checklist: restart notification-service, open /notifications/email-status, create a new Gmail App Password if you forgot the old one, then set GMAIL_USERNAME and GMAIL_APP_PASSWORD in the notification-service run configuration.";
        }
        if (normalized.contains("book")) {
            return "Booking checklist: use only open rentals, choose a start date from today onward, select duration, then book. If a property is already accepted by an owner, choose another open rental.";
        }
        if (normalized.contains("pay") || normalized.contains("payment")) {
            return "Payments open only after the owner accepts the booking. Use UPI, card, or EMI from the booking payment step.";
        }
        if (normalized.contains("password") || normalized.contains("login")) {
            return "Use Forgot password on the login card. Wrong passwords show 'wrong password', and unknown emails show 'email not registered'.";
        }
        if (normalized.contains("owner") || normalized.contains("property")) {
            return "Owners can add, update, and track properties from Manage Properties, then respond to booking requests.";
        }
        return "I can help with login, bookings, payments, owner property management, and navigation inside RentEase.";
    }
}
