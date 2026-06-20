package com.rentease.booking.service;

import com.rentease.booking.dto.BookingResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BookingStreamServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private BookingStreamService bookingStreamService;

    @Test
    void shouldPublishBookingUpdatesToAllExpectedTopics() {
        BookingResponse bookingResponse = new BookingResponse();
        bookingResponse.setUserId(3L);
        bookingResponse.setOwnerId(2L);

        bookingStreamService.publishUpdate("UPDATED", bookingResponse);

        verify(messagingTemplate, times(1))
                .convertAndSend(
                        org.mockito.ArgumentMatchers.eq("/topic/bookings"),
                        org.mockito.ArgumentMatchers.any(Object.class));
        verify(messagingTemplate, times(1))
                .convertAndSend(
                        org.mockito.ArgumentMatchers.eq("/topic/bookings/user/3"),
                        org.mockito.ArgumentMatchers.any(Object.class));
        verify(messagingTemplate, times(1))
                .convertAndSend(
                        org.mockito.ArgumentMatchers.eq("/topic/bookings/owner/2"),
                        org.mockito.ArgumentMatchers.any(Object.class));
    }
}
