package com.rentease.booking.client;

import com.rentease.booking.dto.NotificationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private NotificationClient notificationClient;

    @Test
    void shouldSendNotification() {
        ReflectionTestUtils.setField(notificationClient, "restTemplate", restTemplate);

        notificationClient.sendNotification(new NotificationRequest());

        verify(restTemplate).postForObject(eq("http://NOTIFICATION-SERVICE/notifications"), any(), eq(Void.class));
    }
}
