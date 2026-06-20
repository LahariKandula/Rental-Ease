package com.rentease.notification.service;

import com.rentease.notification.dto.NotificationResponse;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class NotificationStreamService {

    private final List<StreamSubscription> subscriptions = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe(String recipient) {
        SseEmitter emitter = new SseEmitter(0L);
        StreamSubscription subscription = new StreamSubscription(recipient, emitter);
        subscriptions.add(subscription);

        emitter.onCompletion(() -> subscriptions.remove(subscription));
        emitter.onTimeout(() -> {
            emitter.complete();
            subscriptions.remove(subscription);
        });
        emitter.onError(ex -> subscriptions.remove(subscription));

        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data("Subscribed to live notifications for " + recipient));
        } catch (IOException ex) {
            emitter.completeWithError(ex);
        }

        return emitter;
    }

    public void publish(NotificationResponse response) {
        for (StreamSubscription subscription : subscriptions) {
            if (matches(subscription.recipient(), response.getRecipient())) {
                try {
                    subscription.emitter().send(SseEmitter.event()
                            .name("notification")
                            .data(response));
                } catch (IOException ex) {
                    subscription.emitter().completeWithError(ex);
                    subscriptions.remove(subscription);
                }
            }
        }
    }

    private boolean matches(String expected, String actual) {
        return "*".equals(expected) || expected.equalsIgnoreCase(actual);
    }

    private record StreamSubscription(String recipient, SseEmitter emitter) {
    }
}
