package com.rentease.booking.service;

import com.rentease.booking.client.NotificationClient;
import com.rentease.booking.client.PropertyClient;
import com.rentease.booking.client.UserClient;
import com.rentease.booking.dto.BookingRequest;
import com.rentease.booking.dto.PropertyInfoResponse;
import com.rentease.booking.entity.Booking;
import com.rentease.booking.repository.BookingRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private NotificationClient notificationClient;

    @Mock
    private PropertyClient propertyClient;

    @Mock
    private BookingStreamService bookingStreamService;

    @Mock
    private UserClient userClient;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void shouldCreatePendingBookingForTenant() {
        BookingRequest request = new BookingRequest();
        request.setUserId(99L);
        request.setPropertyId(5L);
        request.setDate(LocalDate.of(2026, 4, 20));
        request.setStatus("CONFIRMED");

        PropertyInfoResponse propertyInfo = new PropertyInfoResponse();
        propertyInfo.setPropertyId(5L);
        propertyInfo.setOwnerId(2L);
        propertyInfo.setTitle("Sea View");

        when(bookingRepository.findByPropertyId(5L)).thenReturn(List.of());
        when(propertyClient.getProperty(5L)).thenReturn(propertyInfo);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(1L);
            return booking;
        });

        var response = bookingService.create(request, "TENANT", 3L, "tenant@test.com");

        assertEquals(3L, response.getUserId());
        assertEquals(2L, response.getOwnerId());
        assertEquals("PENDING", response.getStatus());
        assertEquals("Sea View", response.getPropertyTitle());
        verify(notificationClient).sendNotification(any());
        verify(propertyClient).updateBookingStatus(5L, true, 1L, 3L);
        verify(bookingStreamService).publishUpdate(eq("CREATED"), any());
    }

    @Test
    void shouldRejectDoubleBookingOnBlockedDate() {
        PropertyInfoResponse propertyInfo = new PropertyInfoResponse();
        propertyInfo.setPropertyId(5L);
        propertyInfo.setOwnerId(2L);
        propertyInfo.setTitle("Sea View");

        when(propertyClient.getProperty(5L)).thenReturn(propertyInfo);
        when(bookingRepository.findByPropertyId(5L)).thenReturn(List.of(
                new Booking(2L, 7L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "CONFIRMED")
        ));

        BookingRequest request = new BookingRequest();
        request.setUserId(3L);
        request.setPropertyId(5L);
        request.setDate(LocalDate.of(2026, 4, 20));
        request.setStatus("PENDING");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> bookingService.create(request, "TENANT", 3L, "tenant@test.com"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void shouldReturnOwnerBookings() {
        when(bookingRepository.findByOwnerId(2L)).thenReturn(List.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "PENDING")
        ));

        var result = bookingService.getOwnerBookings("OWNER", 2L);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getOwnerId());
    }

    @Test
    void shouldRejectOwnerStatusUpdateForAnotherOwnersBooking() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(
                new Booking(1L, 3L, 5L, 8L, "Hill View", LocalDate.of(2026, 4, 20), "PENDING")
        ));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> bookingService.updateStatus(1L, "CONFIRMED", "OWNER", 2L, "owner@test.com"));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldCreateBookingUsingPropertyName() {
        BookingRequest request = new BookingRequest();
        request.setPropertyName("Sea View");
        request.setDate(LocalDate.of(2026, 4, 21));
        request.setStatus("PENDING");

        PropertyInfoResponse propertyInfo = new PropertyInfoResponse();
        propertyInfo.setPropertyId(5L);
        propertyInfo.setOwnerId(2L);
        propertyInfo.setTitle("Sea View");

        when(propertyClient.getPropertyByTitle("Sea View")).thenReturn(propertyInfo);
        when(bookingRepository.findByPropertyId(5L)).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(10L);
            return booking;
        });

        var response = bookingService.create(request, "TENANT", 3L, "tenant@test.com");

        assertEquals(5L, response.getPropertyId());
        assertEquals("Sea View", response.getPropertyTitle());
        verify(propertyClient).getPropertyByTitle("Sea View");
    }

    @Test
    void shouldReturnAllBookingsForAdmin() {
        when(bookingRepository.findAll()).thenReturn(List.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "PENDING")
        ));

        var responses = bookingService.getAll("ADMIN", null, null);

        assertEquals(1, responses.size());
        assertEquals("Sea View", responses.get(0).getPropertyTitle());
    }

    @Test
    void shouldReturnBookingsByStatusForAdmin() {
        when(bookingRepository.findByStatus("CONFIRMED")).thenReturn(List.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "CONFIRMED")
        ));

        var responses = bookingService.getAll("ADMIN", null, "confirmed");

        assertEquals("CONFIRMED", responses.get(0).getStatus());
    }

    @Test
    void shouldReturnBookingsByUserFromAdminListing() {
        when(bookingRepository.findByUserId(3L)).thenReturn(List.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "PENDING")
        ));

        var responses = bookingService.getAll("ADMIN", 3L, null);

        assertEquals(3L, responses.get(0).getUserId());
    }

    @Test
    void shouldCheckAvailability() {
        when(bookingRepository.existsByPropertyIdAndDateAndStatusIn(eq(5L), eq(LocalDate.of(2026, 4, 20)), any()))
                .thenReturn(false);

        var response = bookingService.checkAvailability(5L, LocalDate.of(2026, 4, 20));

        assertEquals(true, response.isAvailable());
    }

    @Test
    void shouldReturnCalendarOnlyForBlockingBookings() {
        when(bookingRepository.findByPropertyId(5L)).thenReturn(List.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "CONFIRMED"),
                new Booking(2L, 4L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 21), "CANCELLED")
        ));

        var responses = bookingService.getCalendar(5L);

        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getBookingId());
    }

    @Test
    void shouldReturnBookingByIdForTenantOwnerAndAdmin() {
        Booking booking = new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "PENDING");
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertEquals(3L, bookingService.getById(1L, "TENANT", 3L).getUserId());
        assertEquals(2L, bookingService.getById(1L, "OWNER", 2L).getOwnerId());
        assertEquals(1L, bookingService.getById(1L, "ADMIN", 99L).getId());
    }

    @Test
    void shouldReturnInternalBookingById() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "PENDING")
        ));

        var response = bookingService.getInternalById(1L);

        assertEquals("Sea View", response.getPropertyTitle());
    }

    @Test
    void shouldUpdateTenantBookingAndRefreshPropertyStatus() {
        BookingRequest request = new BookingRequest();
        request.setPropertyId(6L);
        request.setDate(LocalDate.of(2026, 5, 1));

        PropertyInfoResponse propertyInfo = new PropertyInfoResponse();
        propertyInfo.setPropertyId(6L);
        propertyInfo.setOwnerId(2L);
        propertyInfo.setTitle("Hill View");

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "PENDING")
        ));
        when(propertyClient.getProperty(6L)).thenReturn(propertyInfo);
        when(bookingRepository.findByPropertyId(6L)).thenReturn(List.of());
        when(bookingRepository.findByPropertyId(5L)).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = bookingService.update(1L, request, "TENANT", 3L, "tenant@test.com");

        assertEquals(6L, response.getPropertyId());
        verify(bookingStreamService).publishUpdate(eq("UPDATED"), any());
    }

    @Test
    void shouldUpdateBookingStatusForOwner() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "PENDING")
        ));
        when(bookingRepository.findByPropertyId(5L)).thenReturn(List.of(
                new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "CONFIRMED")
        ));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = bookingService.updateStatus(1L, "confirmed", "OWNER", 2L, "owner@test.com");

        assertEquals("CONFIRMED", response.getStatus());
        verify(bookingStreamService).publishUpdate(eq("STATUS_CHANGED"), any());
    }

    @Test
    void shouldDeleteOwnBooking() {
        Booking booking = new Booking(1L, 3L, 2L, 5L, "Sea View", LocalDate.of(2026, 4, 20), "PENDING");
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.findByPropertyId(5L)).thenReturn(List.of());

        bookingService.delete(1L, "TENANT", 3L);

        verify(bookingRepository).delete(booking);
        verify(bookingStreamService).publishUpdate(eq("DELETED"), any());
    }

    @Test
    void shouldRejectBookingWithoutProperty() {
        BookingRequest request = new BookingRequest();
        request.setDate(LocalDate.of(2026, 4, 20));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> bookingService.create(request, "TENANT", 3L, "tenant@test.com"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
