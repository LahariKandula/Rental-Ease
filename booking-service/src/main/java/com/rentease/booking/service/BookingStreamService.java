package com.rentease.booking.service;

import com.rentease.booking.dto.BookingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class BookingStreamService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void publishUpdate(String action, BookingResponse booking) {
        BookingUpdateMessage message = new BookingUpdateMessage();
        message.setAction(action);
        message.setBooking(booking);
        messagingTemplate.convertAndSend("/topic/bookings", message);
        messagingTemplate.convertAndSend("/topic/bookings/user/" + booking.getUserId(), message);
        messagingTemplate.convertAndSend("/topic/bookings/owner/" + booking.getOwnerId(), message);
    }

    public static class BookingUpdateMessage {
        private String action;
        private BookingResponse booking;

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public BookingResponse getBooking() {
            return booking;
        }

        public void setBooking(BookingResponse booking) {
            this.booking = booking;
        }
    }
}
