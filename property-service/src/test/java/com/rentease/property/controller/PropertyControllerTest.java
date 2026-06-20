package com.rentease.property.controller;

import com.rentease.property.dto.PropertyAvailabilityResponse;
import com.rentease.property.dto.PropertyRequest;
import com.rentease.property.dto.PropertyResponse;
import com.rentease.property.service.PropertyService;
import java.math.BigDecimal;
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
class PropertyControllerTest {

    @Mock
    private PropertyService propertyService;

    @InjectMocks
    private PropertyController propertyController;

    @Test
    void shouldCreateProperty() {
        PropertyRequest request = new PropertyRequest();
        PropertyResponse response = new PropertyResponse();
        response.setId(1L);

        when(propertyService.create(request, "OWNER", 2L, "owner@example.com")).thenReturn(response);

        var result = propertyController.create(request, "OWNER", 2L, "owner@example.com");

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(1L, result.getBody().getId());
    }

    @Test
    void shouldReturnFilteredProperties() {
        when(propertyService.search(null, null, "Sea", "Chennai", null, BigDecimal.TEN, BigDecimal.valueOf(20)))
                .thenReturn(List.of(new PropertyResponse()));

        var result = propertyController.getAll(null, null, "Sea", "Chennai", null, BigDecimal.TEN, BigDecimal.valueOf(20));

        assertEquals(1, result.getBody().size());
    }

    @Test
    void shouldReturnInternalPropertyInfo() {
        PropertyAvailabilityResponse response = new PropertyAvailabilityResponse();
        response.setPropertyId(1L);

        when(propertyService.getAvailabilityInfo(1L)).thenReturn(response);

        var result = propertyController.getInternalProperty(1L);

        assertEquals(1L, result.getBody().getPropertyId());
    }

    @Test
    void shouldDeleteProperty() {
        var result = propertyController.delete(1L, "ADMIN", 1L);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(propertyService).delete(1L, "ADMIN", 1L);
    }
}
