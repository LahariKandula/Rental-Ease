package com.rentease.property.service;

import com.rentease.property.dto.PropertyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class PropertyStreamService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void publishUpdate(String action, PropertyResponse property) {
        PropertyUpdateMessage message = new PropertyUpdateMessage();
        message.setAction(action);
        message.setProperty(property);
        messagingTemplate.convertAndSend("/topic/properties", message);
        messagingTemplate.convertAndSend("/topic/properties/owner/" + property.getOwnerId(), message);
    }

    public static class PropertyUpdateMessage {
        private String action;
        private PropertyResponse property;

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public PropertyResponse getProperty() {
            return property;
        }

        public void setProperty(PropertyResponse property) {
            this.property = property;
        }
    }
}
