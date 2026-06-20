package com.rentease.property.service;

import com.rentease.property.client.NotificationClient;
import com.rentease.property.dto.NotificationRequest;
import com.rentease.property.dto.PropertyRequest;
import com.rentease.property.entity.Property;
import com.rentease.property.repository.PropertyRepository;
import java.math.BigDecimal;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private PropertyStreamService propertyStreamService;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private PropertyService propertyService;

    @Test
    void shouldCreateOwnerPropertyUsingAuthenticatedOwnerId() {
        PropertyRequest request = new PropertyRequest();
        request.setTitle("Sea View");
        request.setLocation("Chennai");
        request.setPrice(BigDecimal.valueOf(25000));
        request.setOwnerId(99L);

        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
            Property property = invocation.getArgument(0);
            property.setId(1L);
            return property;
        });

        var response = propertyService.create(request, "OWNER", 2L, "owner@example.com");

        assertEquals(2L, response.getOwnerId());
        verify(notificationClient).sendNotification(any(NotificationRequest.class));
        verify(propertyStreamService).publishUpdate(eq("CREATED"), any());
    }

    @Test
    void shouldRejectTenantPropertyCreation() {
        PropertyRequest request = new PropertyRequest();
        request.setTitle("Sea View");
        request.setLocation("Chennai");
        request.setPrice(BigDecimal.valueOf(25000));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> propertyService.create(request, "TENANT", 3L, "tenant@example.com"));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldCreatePropertyWithoutSendingNotificationWhenEmailIsMissing() {
        PropertyRequest request = new PropertyRequest();
        request.setTitle("Sea View");
        request.setLocation("Chennai");
        request.setPrice(BigDecimal.valueOf(25000));

        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
            Property property = invocation.getArgument(0);
            property.setId(1L);
            return property;
        });

        var response = propertyService.create(request, "OWNER", 2L, null);

        assertEquals(2L, response.getOwnerId());
        verify(notificationClient, never()).sendNotification(any(NotificationRequest.class));
        verify(propertyStreamService).publishUpdate(eq("CREATED"), any());
    }

    @Test
    void shouldFilterPropertiesBySearchCriteria() {
        when(propertyRepository.findAll()).thenReturn(List.of(
                new Property(1L, "Sea View", "Chennai", BigDecimal.valueOf(25000), 2L, false, null, null),
                new Property(2L, "Hill View", "Ooty", BigDecimal.valueOf(18000), 2L, true, 5L, 7L),
                new Property(3L, "City Loft", "Chennai", BigDecimal.valueOf(42000), 5L, false, null, null)
        ));

        var results = propertyService.search(null, null, null, "Chennai", false,
                BigDecimal.valueOf(20000), BigDecimal.valueOf(30000));

        assertEquals(1, results.size());
        assertEquals("Sea View", results.get(0).getTitle());
    }

    @Test
    void shouldAllowAdminToUpdateAnyProperty() {
        PropertyRequest request = new PropertyRequest();
        request.setTitle("Updated");
        request.setLocation("Pune");
        request.setPrice(BigDecimal.valueOf(30000));
        request.setOwnerId(8L);

        when(propertyRepository.findById(4L)).thenReturn(Optional.of(
                new Property(4L, "Old", "Mumbai", BigDecimal.valueOf(20000), 90L, false, null, null)));
        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = propertyService.update(4L, request, "ADMIN", 1L);

        assertEquals("Updated", response.getTitle());
        assertEquals(8L, response.getOwnerId());
    }

    @Test
    void shouldLookupPropertyByTitle() {
        when(propertyRepository.findFirstByTitleIgnoreCase("Sea View"))
                .thenReturn(new Property(1L, "Sea View", "Chennai", BigDecimal.valueOf(25000),
                        2L, true, 4L, 3L));

        var response = propertyService.getAvailabilityInfoByTitle("Sea View");

        assertEquals(1L, response.getPropertyId());
        assertEquals(true, response.isBooked());
        assertEquals(4L, response.getCurrentBookingId());
    }

    @Test
    void shouldUpdateBookingStatusOnProperty() {
        var request = new com.rentease.property.dto.PropertyBookingStatusUpdateRequest();
        request.setBooked(true);
        request.setBookingId(8L);
        request.setBookedByUserId(3L);

        when(propertyRepository.findById(4L)).thenReturn(Optional.of(
                new Property(4L, "Old", "Mumbai", BigDecimal.valueOf(20000), 90L, false, null, null)));
        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = propertyService.updateBookingStatus(4L, request);

        assertEquals(true, response.isBooked());
        assertEquals(8L, response.getCurrentBookingId());
        assertEquals(3L, response.getBookedByUserId());
        verify(propertyStreamService).publishUpdate(eq("BOOKING_STATUS_CHANGED"), any());
    }

    @Test
    void shouldReturnPropertiesByOwnerId() {
        when(propertyRepository.findByOwnerId(2L)).thenReturn(List.of(
                new Property(1L, "Sea View", "Chennai", BigDecimal.valueOf(25000), 2L, false, null, null)
        ));

        var responses = propertyService.getByOwnerId(2L);

        assertEquals(1, responses.size());
        assertEquals(2L, responses.get(0).getOwnerId());
    }

    @Test
    void shouldReturnMyPropertiesForOwner() {
        when(propertyRepository.findByOwnerId(2L)).thenReturn(List.of(
                new Property(1L, "Sea View", "Chennai", BigDecimal.valueOf(25000), 2L, false, null, null)
        ));

        var responses = propertyService.getMyProperties("OWNER", 2L);

        assertEquals("Sea View", responses.get(0).getTitle());
    }

    @Test
    void shouldReturnAvailabilityInfoById() {
        when(propertyRepository.findById(4L)).thenReturn(Optional.of(
                new Property(4L, "Old", "Mumbai", BigDecimal.valueOf(20000), 90L, true, 8L, 3L)
        ));

        var response = propertyService.getAvailabilityInfo(4L);

        assertEquals(4L, response.getPropertyId());
        assertEquals(true, response.isBooked());
    }

    @Test
    void shouldRejectBlankTitleAvailabilityLookup() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> propertyService.getAvailabilityInfoByTitle(" "));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void shouldReturnPropertyById() {
        when(propertyRepository.findById(4L)).thenReturn(Optional.of(
                new Property(4L, "Sea View", "Chennai", BigDecimal.valueOf(25000), 2L, false, null, null)
        ));

        var response = propertyService.getById(4L);

        assertEquals("Sea View", response.getTitle());
    }

    @Test
    void shouldAllowOwnerToUpdateOwnProperty() {
        PropertyRequest request = new PropertyRequest();
        request.setTitle("Updated");
        request.setLocation("Pune");
        request.setPrice(BigDecimal.valueOf(30000));
        request.setImageUrl("  http://image.test/home.jpg  ");

        when(propertyRepository.findById(4L)).thenReturn(Optional.of(
                new Property(4L, "Old", "Mumbai", BigDecimal.valueOf(20000), 2L, false, null, null)
        ));
        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = propertyService.update(4L, request, "OWNER", 2L);

        assertEquals("Updated", response.getTitle());
        assertEquals(2L, response.getOwnerId());
        assertEquals("http://image.test/home.jpg", response.getImageUrl());
        verify(propertyStreamService).publishUpdate(eq("UPDATED"), any());
    }

    @Test
    void shouldRejectOwnerUpdatingAnotherOwnersProperty() {
        PropertyRequest request = new PropertyRequest();
        request.setTitle("Updated");
        request.setLocation("Pune");
        request.setPrice(BigDecimal.valueOf(30000));

        when(propertyRepository.findById(4L)).thenReturn(Optional.of(
                new Property(4L, "Old", "Mumbai", BigDecimal.valueOf(20000), 99L, false, null, null)
        ));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> propertyService.update(4L, request, "OWNER", 2L));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldDeleteOwnProperty() {
        Property property = new Property(4L, "Old", "Mumbai", BigDecimal.valueOf(20000), 2L, false, null, null);
        when(propertyRepository.findById(4L)).thenReturn(Optional.of(property));

        propertyService.delete(4L, "OWNER", 2L);

        verify(propertyRepository).delete(property);
        verify(propertyStreamService).publishUpdate(eq("DELETED"), any());
    }

    @Test
    void shouldReturnNotFoundForMissingProperty() {
        when(propertyRepository.findById(404L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> propertyService.getById(404L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
