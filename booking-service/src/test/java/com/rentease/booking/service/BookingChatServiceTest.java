package com.rentease.booking.service;

import com.rentease.booking.client.NotificationClient;
import com.rentease.booking.client.UserClient;
import com.rentease.booking.dto.ChatMessageRequest;
import com.rentease.booking.dto.NotificationRequest;
import com.rentease.booking.dto.UserInfoResponse;
import com.rentease.booking.entity.Booking;
import com.rentease.booking.entity.ChatMessage;
import com.rentease.booking.repository.BookingRepository;
import com.rentease.booking.repository.ChatMessageRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingChatServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private NotificationClient notificationClient;

    @Mock
    private UserClient userClient;

    @InjectMocks
    private BookingChatService bookingChatService;

    @Test
    void shouldReturnMessagesForTenantOnOwnBooking() {
        Booking booking = booking();
        ChatMessage message = message("TENANT", 3L, "hello");
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(chatMessageRepository.findByBookingIdOrderByCreatedAtAsc(1L)).thenReturn(List.of(message));

        var responses = bookingChatService.getMessages(1L, "TENANT", 3L);

        assertEquals(1, responses.size());
        assertEquals("hello", responses.get(0).getMessage());
        assertEquals("TENANT", responses.get(0).getSenderRole());
    }

    @Test
    void shouldAllowAdminToReadAnyBookingChat() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking()));
        when(chatMessageRepository.findByBookingIdOrderByCreatedAtAsc(1L)).thenReturn(List.of());

        var responses = bookingChatService.getMessages(1L, "ADMIN", 99L);

        assertEquals(0, responses.size());
    }

    @Test
    void shouldRejectTenantReadingAnotherTenantBookingChat() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking()));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> bookingChatService.getMessages(1L, "TENANT", 44L));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldRejectUnknownRole() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking()));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> bookingChatService.getMessages(1L, "GUEST", 3L));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldSendMessageAndNotifyTheOtherUser() {
        Booking booking = booking();
        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage("  Is the flat still available?  ");
        UserInfoResponse owner = new UserInfoResponse();
        owner.setId(8L);
        owner.setEmail("owner@test.com");

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(chatMessageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage saved = invocation.getArgument(0);
            saved.setId(10L);
            saved.setCreatedAt(LocalDateTime.of(2026, 5, 1, 10, 0));
            return saved;
        });
        when(userClient.getUser(8L)).thenReturn(Optional.of(owner));

        var response = bookingChatService.sendMessage(1L, request, "TENANT", 3L, "tenant@test.com");

        assertEquals(10L, response.getId());
        assertEquals("Is the flat still available?", response.getMessage());
        ArgumentCaptor<NotificationRequest> notificationCaptor = ArgumentCaptor.forClass(NotificationRequest.class);
        verify(notificationClient).sendNotification(notificationCaptor.capture());
        assertEquals("owner@test.com", notificationCaptor.getValue().getRecipient());
        assertEquals("CHAT_MESSAGE_RECEIVED", notificationCaptor.getValue().getType());
    }

    @Test
    void shouldSkipNotificationWhenRecipientCannotBeResolved() {
        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage("Admin note");
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking()));
        when(chatMessageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userClient.getUser(3L)).thenReturn(Optional.empty());

        bookingChatService.sendMessage(1L, request, "ADMIN", 99L, "admin@test.com");

        verify(notificationClient, never()).sendNotification(any());
    }

    @Test
    void shouldReturnNotFoundForMissingBooking() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> bookingChatService.getMessages(1L, "TENANT", 3L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    private Booking booking() {
        return new Booking(1L, 3L, 8L, 5L, "Sea View", LocalDate.of(2026, 5, 10), "CONFIRMED");
    }

    private ChatMessage message(String role, Long senderId, String text) {
        ChatMessage message = new ChatMessage();
        message.setId(2L);
        message.setBookingId(1L);
        message.setSenderRole(role);
        message.setSenderUserId(senderId);
        message.setSenderEmail("tenant@test.com");
        message.setMessage(text);
        message.setCreatedAt(LocalDateTime.of(2026, 5, 1, 9, 0));
        return message;
    }
}
