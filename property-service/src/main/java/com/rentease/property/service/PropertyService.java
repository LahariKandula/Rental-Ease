package com.rentease.property.service;

import com.rentease.property.client.NotificationClient;
import com.rentease.property.dto.NotificationRequest;
import com.rentease.property.dto.PropertyAvailabilityResponse;
import com.rentease.property.dto.PropertyBookingStatusUpdateRequest;
import com.rentease.property.dto.PropertyRequest;
import com.rentease.property.dto.PropertyResponse;
import com.rentease.property.entity.Property;
import com.rentease.property.repository.PropertyRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private PropertyStreamService propertyStreamService;

    @Autowired
    private NotificationClient notificationClient;

    public PropertyResponse create(PropertyRequest request, String role, Long userId, String email) {
        requireOwnerOrAdmin(role);

        Property property = new Property();
        property.setTitle(request.getTitle());
        property.setLocation(request.getLocation());
        property.setPrice(request.getPrice());
        property.setImageUrl(cleanImageUrl(request.getImageUrl()));
        property.setOwnerId(resolveOwnerId(role, userId, request.getOwnerId()));
        PropertyResponse response = mapToResponse(propertyRepository.save(property));
        sendPropertyCreatedNotification(response, email);
        propertyStreamService.publishUpdate("CREATED", response);
        return response;
    }

    public List<PropertyResponse> search(Long ownerId, String query, String title, String location,
                                         Boolean booked, BigDecimal minPrice, BigDecimal maxPrice,
                                         int page, int size, String sort) {
        List<PropertyResponse> responses = new ArrayList<>();
        for (Property property : propertyRepository.findAll()) {
            if (matches(property, ownerId, query, title, location, booked, minPrice, maxPrice)) {
                responses.add(mapToResponse(property));
            }
        }
        responses.sort(resolveSort(sort));
        return paginate(responses, page, size);
    }

    public List<PropertyResponse> search(Long ownerId, String query, String title, String location,
                                         Boolean booked, BigDecimal minPrice, BigDecimal maxPrice) {
        return search(ownerId, query, title, location, booked, minPrice, maxPrice, 0, 200, "id,asc");
    }

    public List<PropertyResponse> getByOwnerId(Long ownerId) {
        List<PropertyResponse> responses = new ArrayList<>();
        for (Property property : propertyRepository.findByOwnerId(ownerId)) {
            responses.add(mapToResponse(property));
        }
        return responses;
    }

    public List<PropertyResponse> getMyProperties(String role, Long userId) {
        requireOwnerOrAdmin(role);
        return getByOwnerId(userId);
    }

    public PropertyAvailabilityResponse getAvailabilityInfo(Long propertyId) {
        return mapToAvailability(findProperty(propertyId));
    }

    public PropertyAvailabilityResponse getAvailabilityInfoByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Property title is required");
        }

        Property property = propertyRepository.findFirstByTitleIgnoreCase(title.trim());
        if (property == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found");
        }
        return mapToAvailability(property);
    }

    public PropertyResponse updateBookingStatus(Long propertyId, PropertyBookingStatusUpdateRequest request) {
        Property property = findProperty(propertyId);
        property.setBooked(request.isBooked());
        property.setCurrentBookingId(request.isBooked() ? request.getBookingId() : null);
        property.setBookedByUserId(request.isBooked() ? request.getBookedByUserId() : null);
        PropertyResponse response = mapToResponse(propertyRepository.save(property));
        propertyStreamService.publishUpdate("BOOKING_STATUS_CHANGED", response);
        return response;
    }

    public PropertyResponse getById(Long id) {
        return mapToResponse(findProperty(id));
    }

    public PropertyResponse update(Long id, PropertyRequest request, String role, Long userId) {
        requireOwnerOrAdmin(role);
        Property property = findProperty(id);
        ensureOwnershipOrAdmin(property, role, userId);
        property.setTitle(request.getTitle());
        property.setLocation(request.getLocation());
        property.setPrice(request.getPrice());
        property.setImageUrl(cleanImageUrl(request.getImageUrl()));
        property.setOwnerId(resolveOwnerId(role, userId, request.getOwnerId()));
        PropertyResponse response = mapToResponse(propertyRepository.save(property));
        propertyStreamService.publishUpdate("UPDATED", response);
        return response;
    }

    public void delete(Long id, String role, Long userId) {
        requireOwnerOrAdmin(role);
        Property property = findProperty(id);
        ensureOwnershipOrAdmin(property, role, userId);
        PropertyResponse response = mapToResponse(property);
        propertyRepository.delete(property);
        propertyStreamService.publishUpdate("DELETED", response);
    }

    private boolean matches(Property property, Long ownerId, String query, String title, String location,
                            Boolean booked, BigDecimal minPrice, BigDecimal maxPrice) {
        if (ownerId != null && !ownerId.equals(property.getOwnerId())) {
            return false;
        }
        if (booked != null && booked.booleanValue() != property.isBooked()) {
            return false;
        }
        if (query != null && !query.isBlank()) {
            String normalizedQuery = query.toLowerCase();
            boolean queryMatch = (property.getTitle() != null
                    && property.getTitle().toLowerCase().contains(normalizedQuery))
                    || (property.getLocation() != null
                    && property.getLocation().toLowerCase().contains(normalizedQuery));
            if (!queryMatch) {
                return false;
            }
        }
        if (title != null && !title.isBlank()
                && (property.getTitle() == null
                || !property.getTitle().toLowerCase().contains(title.toLowerCase()))) {
            return false;
        }
        if (location != null && !location.isBlank()
                && (property.getLocation() == null
                || !property.getLocation().toLowerCase().contains(location.toLowerCase()))) {
            return false;
        }
        if (minPrice != null && (property.getPrice() == null || property.getPrice().compareTo(minPrice) < 0)) {
            return false;
        }
        if (maxPrice != null && (property.getPrice() == null || property.getPrice().compareTo(maxPrice) > 0)) {
            return false;
        }
        return true;
    }

    private Comparator<PropertyResponse> resolveSort(String sort) {
        String normalized = sort == null ? "id,asc" : sort.toLowerCase();
        Comparator<PropertyResponse> comparator;
        if (normalized.startsWith("price")) {
            comparator = Comparator.comparing(PropertyResponse::getPrice, Comparator.nullsLast(BigDecimal::compareTo));
        } else if (normalized.startsWith("title")) {
            comparator = Comparator.comparing(PropertyResponse::getTitle, Comparator.nullsLast(String::compareToIgnoreCase));
        } else if (normalized.startsWith("location")) {
            comparator = Comparator.comparing(PropertyResponse::getLocation, Comparator.nullsLast(String::compareToIgnoreCase));
        } else {
            comparator = Comparator.comparing(PropertyResponse::getId, Comparator.nullsLast(Long::compareTo));
        }
        return normalized.endsWith(",desc") ? comparator.reversed() : comparator;
    }

    private List<PropertyResponse> paginate(List<PropertyResponse> responses, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 200);
        int fromIndex = safePage * safeSize;
        if (fromIndex >= responses.size()) {
            return List.of();
        }
        int toIndex = Math.min(fromIndex + safeSize, responses.size());
        return responses.subList(fromIndex, toIndex);
    }

    private Long resolveOwnerId(String role, Long userId, Long requestedOwnerId) {
        if ("OWNER".equalsIgnoreCase(role)) {
            return userId;
        }
        return requestedOwnerId != null ? requestedOwnerId : userId;
    }

    private void requireOwnerOrAdmin(String role) {
        if (!"OWNER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Owner or admin access required");
        }
    }

    private void ensureOwnershipOrAdmin(Property property, String role, Long userId) {
        if (!"ADMIN".equalsIgnoreCase(role) && !property.getOwnerId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can manage only your own properties");
        }
    }

    private Property findProperty(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));
    }

    private PropertyResponse mapToResponse(Property property) {
        PropertyResponse response = new PropertyResponse();
        response.setId(property.getId());
        response.setTitle(property.getTitle());
        response.setLocation(property.getLocation());
        response.setPrice(property.getPrice());
        response.setImageUrl(property.getImageUrl());
        response.setOwnerId(property.getOwnerId());
        response.setBooked(property.isBooked());
        response.setCurrentBookingId(property.getCurrentBookingId());
        response.setBookedByUserId(property.getBookedByUserId());
        return response;
    }

    private String cleanImageUrl(String imageUrl) {
        return imageUrl == null || imageUrl.isBlank() ? null : imageUrl.trim();
    }

    private PropertyAvailabilityResponse mapToAvailability(Property property) {
        PropertyAvailabilityResponse response = new PropertyAvailabilityResponse();
        response.setPropertyId(property.getId());
        response.setOwnerId(property.getOwnerId());
        response.setTitle(property.getTitle());
        response.setLocation(property.getLocation());
        response.setPrice(property.getPrice());
        response.setBooked(property.isBooked());
        response.setCurrentBookingId(property.getCurrentBookingId());
        response.setBookedByUserId(property.getBookedByUserId());
        return response;
    }

    private void sendPropertyCreatedNotification(PropertyResponse property, String email) {
        if (email == null || email.isBlank()) {
            return;
        }

        NotificationRequest request = new NotificationRequest();
        request.setType("PROPERTY_CREATED");
        request.setRecipient(email.trim());
        request.setMessage("Your property was added to RentEase. Title: " + property.getTitle()
                + ". Location: " + property.getLocation()
                + ". Monthly rent: " + property.getPrice()
                + ". Property ID: " + property.getId() + ".");
        notificationClient.sendNotification(request);
    }
}
