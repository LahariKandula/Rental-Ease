package com.rentease.notification.service;

import com.rentease.notification.dto.NotificationRequest;
import java.util.Map;
import java.util.logging.Logger;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {

    private static final Logger LOGGER = Logger.getLogger(NotificationEventListener.class.getName());

    @Autowired
    private NotificationService notificationService;

    @RabbitListener(queues = "${rentease.messaging.notifications.queue}")
    public void handleNotificationEvent(Map<String, String> event) {
        NotificationRequest request = new NotificationRequest();
        request.setType(event.get("type"));
        request.setRecipient(event.get("recipient"));
        request.setMessage(event.get("message"));

        notificationService.send(request);
        LOGGER.info("RabbitMQ notification event consumed for recipient: " + request.getRecipient());
    }
}
