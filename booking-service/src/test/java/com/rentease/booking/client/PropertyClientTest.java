package com.rentease.booking.client;

import com.rentease.booking.dto.PropertyInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PropertyClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private PropertyClient propertyClient;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(propertyClient, "restTemplate", restTemplate);
    }

    @Test
    void shouldReturnPropertyInfo() {
        PropertyInfoResponse response = new PropertyInfoResponse();
        response.setPropertyId(9L);
        when(restTemplate.getForObject("http://PROPERTY-SERVICE/properties/internal/9", PropertyInfoResponse.class))
                .thenReturn(response);

        var result = propertyClient.getProperty(9L);

        assertEquals(9L, result.getPropertyId());
    }

    @Test
    void shouldThrowServiceUnavailableWhenLookupFails() {
        when(restTemplate.getForObject("http://PROPERTY-SERVICE/properties/internal/9", PropertyInfoResponse.class))
                .thenThrow(new RuntimeException("down"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> propertyClient.getProperty(9L));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }

    @Test
    void shouldReturnPropertyInfoByTitle() {
        PropertyInfoResponse response = new PropertyInfoResponse();
        response.setPropertyId(5L);

        when(restTemplate.getForObject("http://PROPERTY-SERVICE/properties/internal/lookup?title=Sea+View",
                PropertyInfoResponse.class)).thenReturn(response);

        var result = propertyClient.getPropertyByTitle("Sea View");

        assertEquals(5L, result.getPropertyId());
    }

    @Test
    void shouldUpdatePropertyBookingStatus() {
        when(restTemplate.exchange(
                eq("http://PROPERTY-SERVICE/properties/internal/5/booking-status"),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(PropertyInfoResponse.class)))
                .thenReturn(ResponseEntity.ok(new PropertyInfoResponse()));

        propertyClient.updateBookingStatus(5L, true, 7L, 3L);

        verify(restTemplate).exchange(
                eq("http://PROPERTY-SERVICE/properties/internal/5/booking-status"),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(PropertyInfoResponse.class));
    }
}
