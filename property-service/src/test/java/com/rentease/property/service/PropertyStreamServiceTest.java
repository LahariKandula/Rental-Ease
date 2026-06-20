package com.rentease.property.service;

import com.rentease.property.dto.PropertyResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PropertyStreamServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private PropertyStreamService propertyStreamService;

    @Test
    void shouldPublishPropertyUpdatesToAllExpectedTopics() {
        PropertyResponse propertyResponse = new PropertyResponse();
        propertyResponse.setOwnerId(2L);

        propertyStreamService.publishUpdate("CREATED", propertyResponse);

        verify(messagingTemplate, times(1))
                .convertAndSend(
                        org.mockito.ArgumentMatchers.eq("/topic/properties"),
                        org.mockito.ArgumentMatchers.any(Object.class));
        verify(messagingTemplate, times(1))
                .convertAndSend(
                        org.mockito.ArgumentMatchers.eq("/topic/properties/owner/2"),
                        org.mockito.ArgumentMatchers.any(Object.class));
    }
}

class PropertyUpdateMessageTest {

    @Test
    void shouldStoreUpdateMessageFields() {
        PropertyStreamService.PropertyUpdateMessage message = new PropertyStreamService.PropertyUpdateMessage();
        PropertyResponse propertyResponse = new PropertyResponse();

        message.setAction("UPDATED");
        message.setProperty(propertyResponse);

        assertEquals("UPDATED", message.getAction());
        assertEquals(propertyResponse, message.getProperty());
    }
}
