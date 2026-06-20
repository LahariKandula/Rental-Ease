package com.rentease.property.controller;

import com.rentease.property.dto.PropertyAvailabilityResponse;
import com.rentease.property.dto.PropertyBookingStatusUpdateRequest;
import com.rentease.property.dto.PropertyRequest;
import com.rentease.property.dto.PropertyResponse;
import com.rentease.property.service.PropertyService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/properties")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    @PostMapping
    public ResponseEntity<PropertyResponse> create(@Valid @RequestBody PropertyRequest request,
                                                   @RequestHeader("X-Auth-Role") String role,
                                                   @RequestHeader("X-Auth-User-Id") Long userId,
                                                   @RequestHeader(value = "X-Auth-User", required = false) String email) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.create(request, role, userId, email));
    }

    @GetMapping
    public ResponseEntity<List<PropertyResponse>> getAll(@RequestParam(required = false) Long ownerId,
                                                         @RequestParam(required = false) String query,
                                                         @RequestParam(required = false) String title,
                                                         @RequestParam(required = false) String location,
                                                         @RequestParam(required = false) Boolean booked,
                                                         @RequestParam(required = false) BigDecimal minPrice,
                                                         @RequestParam(required = false) BigDecimal maxPrice,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "200") int size,
                                                         @RequestParam(defaultValue = "id,asc") String sort) {
        return ResponseEntity.ok(propertyService.search(ownerId, query, title, location, booked, minPrice, maxPrice,
                page, size, sort));
    }

    public ResponseEntity<List<PropertyResponse>> getAll(Long ownerId, String query, String title, String location,
                                                         Boolean booked, BigDecimal minPrice, BigDecimal maxPrice) {
        return getAll(ownerId, query, title, location, booked, minPrice, maxPrice, 0, 200, "id,asc");
    }

    @GetMapping("/my")
    public ResponseEntity<List<PropertyResponse>> getMyProperties(@RequestHeader("X-Auth-Role") String role,
                                                                  @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(propertyService.getMyProperties(role, userId));
    }

    @GetMapping("/internal/{id}")
    public ResponseEntity<PropertyAvailabilityResponse> getInternalProperty(@PathVariable Long id) {
        return ResponseEntity.ok(propertyService.getAvailabilityInfo(id));
    }

    @GetMapping("/internal/lookup")
    public ResponseEntity<PropertyAvailabilityResponse> getInternalPropertyByTitle(@RequestParam String title) {
        return ResponseEntity.ok(propertyService.getAvailabilityInfoByTitle(title));
    }

    @PutMapping("/internal/{id}/booking-status")
    public ResponseEntity<PropertyResponse> updateBookingStatus(@PathVariable Long id,
                                                                @RequestBody PropertyBookingStatusUpdateRequest request) {
        return ResponseEntity.ok(propertyService.updateBookingStatus(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(propertyService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropertyResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody PropertyRequest request,
                                                   @RequestHeader("X-Auth-Role") String role,
                                                   @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(propertyService.update(id, request, role, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestHeader("X-Auth-Role") String role,
                                       @RequestHeader("X-Auth-User-Id") Long userId) {
        propertyService.delete(id, role, userId);
        return ResponseEntity.noContent().build();
    }
}
