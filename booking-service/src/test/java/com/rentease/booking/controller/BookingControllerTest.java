package com.rentease.booking.controller;

import com.rentease.booking.dto.BookingConflictResponse;
import com.rentease.booking.dto.BookingRequest;
import com.rentease.booking.dto.BookingResponse;
import com.rentease.booking.dto.BookingStatusUpdateRequest;
import com.rentease.booking.service.BookingService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    @Mock
    private BookingService bookingService;

    @InjectMocks
    private BookingController bookingController;

    @Test
    void shouldCreateBooking() {
        BookingRequest request = new BookingRequest();
        BookingResponse response = new BookingResponse();
        response.setId(1L);

        when(bookingService.create(request, "TENANT", 3L, "tenant@test.com")).thenReturn(response);

        var result = bookingController.create(request, "TENANT", 3L, "tenant@test.com");

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(1L, result.getBody().getId());
    }

    @Test
    void shouldReturnAvailability() {
        BookingConflictResponse response = new BookingConflictResponse();
        response.setAvailable(true);

        when(bookingService.checkAvailability(1L, LocalDate.of(2026, 4, 20))).thenReturn(response);

        var result = bookingController.checkAvailability(1L, "2026-04-20");

        assertEquals(true, result.getBody().isAvailable());
    }

    @Test
    void shouldReturnMyBookings() {
        when(bookingService.getByUserId(3L)).thenReturn(List.of(new BookingResponse()));

        var result = bookingController.getMyBookings(3L);

        assertEquals(1, result.getBody().size());
    }

    @Test
    void shouldUpdateBookingStatus() {
        BookingStatusUpdateRequest request = new BookingStatusUpdateRequest();
        request.setStatus("CONFIRMED");
        BookingResponse response = new BookingResponse();
        response.setStatus("CONFIRMED");

        when(bookingService.updateStatus(1L, "CONFIRMED", "OWNER", 2L, "owner@test.com")).thenReturn(response);

        var result = bookingController.updateStatus(1L, request, "OWNER", 2L, "owner@test.com");

        assertEquals("CONFIRMED", result.getBody().getStatus());
    }

    @Test
    void shouldDeleteBooking() {
        var result = bookingController.delete(1L, "TENANT", 3L);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(bookingService).delete(1L, "TENANT", 3L);
    }
}
