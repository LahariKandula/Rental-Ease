package com.rentease.payment.client;

import com.rentease.payment.dto.NotificationRequest;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class NotificationClient {

    private static final Logger LOGGER = Logger.getLogger(NotificationClient.class.getName());

    @Autowired
    @Qualifier("loadBalancedRestTemplate")
    private RestTemplate restTemplate;

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Value("${rentease.messaging.notifications.exchange:rentease.notifications.exchange}")
    private String notificationExchange;

    @Value("${rentease.messaging.notifications.routing-key:rentease.notifications.created}")
    private String notificationRoutingKey;

    public void sendNotification(NotificationRequest request) {
        if (rabbitTemplate != null) {
            try {
                rabbitTemplate.convertAndSend(notificationExchange, notificationRoutingKey, toEvent(request));
                return;
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "RabbitMQ notification dispatch failed, falling back to REST: {0}",
                        ex.getMessage());
            }
        }

        try {
            restTemplate.postForObject("http://NOTIFICATION-SERVICE/notifications", request, Void.class);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Notification dispatch failed: {0}", ex.getMessage());
        }
    }

    private Map<String, String> toEvent(NotificationRequest request) {
        return Map.of(
                "type", request.getType(),
                "recipient", request.getRecipient(),
                "message", request.getMessage()
        );
    }
}
