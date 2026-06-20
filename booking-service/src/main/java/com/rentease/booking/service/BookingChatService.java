package com.rentease.booking.service;

import com.rentease.booking.client.NotificationClient;
import com.rentease.booking.client.UserClient;
import com.rentease.booking.dto.ChatMessageRequest;
import com.rentease.booking.dto.ChatMessageResponse;
import com.rentease.booking.dto.NotificationRequest;
import com.rentease.booking.entity.Booking;
import com.rentease.booking.entity.ChatMessage;
import com.rentease.booking.repository.BookingRepository;
import com.rentease.booking.repository.ChatMessageRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingChatService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private NotificationClient notificationClient;

    @Autowired
    private UserClient userClient;

    public List<ChatMessageResponse> getMessages(Long bookingId, String role, Long userId) {
        Booking booking = findBooking(bookingId);
        ensureBookingAccess(booking, role, userId);
        List<ChatMessageResponse> responses = new ArrayList<>();
        for (ChatMessage message : chatMessageRepository.findByBookingIdOrderByCreatedAtAsc(bookingId)) {
            responses.add(mapToResponse(message));
        }
        return responses;
    }

    public ChatMessageResponse sendMessage(Long bookingId, ChatMessageRequest request, String role,
                                           Long userId, String email) {
        Booking booking = findBooking(bookingId);
        ensureBookingAccess(booking, role, userId);

        ChatMessage message = new ChatMessage();
        message.setBookingId(bookingId);
        message.setSenderUserId(userId);
        message.setSenderRole(role.toUpperCase());
        message.setSenderEmail(email);
        message.setMessage(request.getMessage().trim());
        ChatMessage saved = chatMessageRepository.save(message);
        sendChatNotification(booking, saved);
        return mapToResponse(saved);
    }

    private Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private void ensureBookingAccess(Booking booking, String role, Long userId) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return;
        }
        if ("OWNER".equalsIgnoreCase(role)) {
            if (!booking.getOwnerId().equals(userId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can access only chats for your properties");
            }
            return;
        }
        if ("TENANT".equalsIgnoreCase(role)) {
            if (!booking.getUserId().equals(userId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can access only your own booking chats");
            }
            return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chat access denied");
    }

    private ChatMessageResponse mapToResponse(ChatMessage message) {
        ChatMessageResponse response = new ChatMessageResponse();
        response.setId(message.getId());
        response.setBookingId(message.getBookingId());
        response.setSenderUserId(message.getSenderUserId());
        response.setSenderRole(message.getSenderRole());
        response.setSenderEmail(message.getSenderEmail());
        response.setMessage(message.getMessage());
        response.setCreatedAt(message.getCreatedAt());
        return response;
    }

    private void sendChatNotification(Booking booking, ChatMessage message) {
        Long recipientUserId = resolveRecipientUserId(booking, message);
        userClient.getUser(recipientUserId).ifPresent(recipient -> {
            NotificationRequest request = new NotificationRequest();
            request.setType("CHAT_MESSAGE_RECEIVED");
            request.setRecipient(recipient.getEmail());
            request.setMessage("You received a new RentEase message for booking " + booking.getId()
                    + " (" + booking.getPropertyTitle() + ") from " + message.getSenderRole()
                    + ". Message: " + message.getMessage());
            notificationClient.sendNotification(request);
        });
    }

    private Long resolveRecipientUserId(Booking booking, ChatMessage message) {
        if ("TENANT".equalsIgnoreCase(message.getSenderRole())) {
            return booking.getOwnerId();
        }
        if ("OWNER".equalsIgnoreCase(message.getSenderRole())) {
            return booking.getUserId();
        }
        return booking.getUserId();
    }
}
