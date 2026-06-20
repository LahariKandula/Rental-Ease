package com.rentease.booking.service;

import com.rentease.booking.client.NotificationClient;
import com.rentease.booking.client.PropertyClient;
import com.rentease.booking.client.UserClient;
import com.rentease.booking.dto.BookingCalendarResponse;
import com.rentease.booking.dto.BookingConflictResponse;
import com.rentease.booking.dto.BookingRequest;
import com.rentease.booking.dto.BookingResponse;
import com.rentease.booking.dto.NotificationRequest;
import com.rentease.booking.dto.PropertyInfoResponse;
import com.rentease.booking.dto.UserInfoResponse;
import com.rentease.booking.entity.Booking;
import com.rentease.booking.repository.BookingRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {

    private static final List<String> BLOCKING_STATUSES = List.of("PENDING", "CONFIRMED", "PROCESSING", "COMPLETED");
    private static final List<String> DUPLICATE_GUARD_STATUSES = List.of("PENDING", "CONFIRMED", "PROCESSING", "COMPLETED");

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private NotificationClient notificationClient;

    @Autowired
    private PropertyClient propertyClient;

    @Autowired
    private UserClient userClient;

    @Autowired
    private BookingStreamService bookingStreamService;

    @EventListener(ApplicationReadyEvent.class)
    public void repairPropertyBookingStatusesOnStartup() {
        repairPropertyBookingStatuses();
    }

    public int repairPropertyBookingStatuses() {
        Set<Long> propertyIds = new HashSet<>();
        for (Booking booking : bookingRepository.findAll()) {
            if (booking.getPropertyId() != null) {
                propertyIds.add(booking.getPropertyId());
            }
        }
        for (Long propertyId : propertyIds) {
            try {
                refreshPropertyBookingStatus(propertyId);
            } catch (ResponseStatusException ignored) {
                // The explicit repair endpoint can be run later if property-service is still starting.
            }
        }
        return propertyIds.size();
    }

    public synchronized BookingResponse create(BookingRequest request, String role, Long userId, String email) {
        requireTenantOrAdmin(role);
        validateBookingRequest(request);
        PropertyInfoResponse property = resolveProperty(request);
        LocalDate startDate = resolveStartDate(request);
        LocalDate endDate = resolveEndDate(request);
        int durationMonths = resolveDurationMonths(request);
        Long resolvedUserId = resolveUserId(role, userId, request.getUserId());
        preventDuplicateBooking(resolvedUserId, property.getPropertyId(), startDate, endDate, null);
        validateAvailability(property.getPropertyId(), startDate, endDate, null, true);

        Booking booking = new Booking();
        booking.setUserId(resolvedUserId);
        booking.setOwnerId(property.getOwnerId());
        booking.setPropertyId(property.getPropertyId());
        booking.setPropertyTitle(property.getTitle());
        booking.setDate(startDate);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setDurationMonths(durationMonths);
        booking.setMonthlyRent(property.getPrice());
        booking.setTotalAmount(calculateTotalAmount(property.getPrice(), durationMonths));
        booking.setStatus("TENANT".equalsIgnoreCase(role) ? "PENDING" : normalizeStatus(request.getStatus()));

        Booking savedBooking = bookingRepository.save(booking);
        refreshPropertyBookingStatusAfterChange(savedBooking);
        BookingResponse response = mapToResponse(savedBooking);
        sendBookingCreatedNotifications(savedBooking, email);
        bookingStreamService.publishUpdate("CREATED", response);
        return response;
    }

    public List<BookingResponse> getAll(String role, Long userId, String status) {
        requireAdmin(role);
        if (userId != null) {
            return getByUserId(userId);
        }
        if (status != null && !status.isBlank()) {
            List<BookingResponse> responses = new ArrayList<>();
            for (Booking booking : bookingRepository.findByStatus(status.toUpperCase())) {
                responses.add(mapToResponse(booking));
            }
            return responses;
        }

        List<BookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookingRepository.findAll()) {
            responses.add(mapToResponse(booking));
        }
        return responses;
    }

    public List<BookingResponse> getByUserId(Long userId) {
        List<BookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookingRepository.findByUserId(userId)) {
            responses.add(mapToResponse(booking));
        }
        return responses;
    }

    public List<BookingResponse> getOwnerBookings(String role, Long ownerId) {
        requireOwnerOrAdmin(role);
        List<BookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookingRepository.findByOwnerId(ownerId)) {
            responses.add(mapToResponse(booking));
        }
        return responses;
    }

    public BookingConflictResponse checkAvailability(Long propertyId, LocalDate startDate, LocalDate endDate) {
        validateStayDates(startDate, endDate);
        BookingConflictResponse response = new BookingConflictResponse();
        response.setPropertyId(propertyId);
        response.setDate(startDate);
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        try {
            response.setAvailable(!hasBlockingOverlap(propertyId, startDate, endDate, null));
        } catch (RuntimeException ex) {
            response.setAvailable(true);
        }
        return response;
    }

    public BookingConflictResponse checkAvailability(Long propertyId, LocalDate date) {
        return checkAvailability(propertyId, date, date);
    }

    public List<BookingCalendarResponse> getCalendar(Long propertyId) {
        List<BookingCalendarResponse> responses = new ArrayList<>();
        for (Booking booking : bookingRepository.findByPropertyId(propertyId)) {
            if (BLOCKING_STATUSES.contains(booking.getStatus())) {
                BookingCalendarResponse response = new BookingCalendarResponse();
                response.setBookingId(booking.getId());
                response.setPropertyId(booking.getPropertyId());
                response.setDate(booking.getDate());
                response.setStatus(booking.getStatus());
                responses.add(response);
            }
        }
        return responses;
    }

    public BookingResponse getById(Long id, String role, Long userId) {
        Booking booking = findBooking(id);
        ensureBookingAccess(booking, role, userId);
        return mapToResponse(booking);
    }

    public BookingResponse getInternalById(Long id) {
        return mapToResponse(findBooking(id));
    }

    public BookingResponse update(Long id, BookingRequest request, String role, Long userId, String email) {
        requireTenantOrAdmin(role);
        Booking booking = findBooking(id);
        ensureBookingAccess(booking, role, userId);
        validateBookingRequest(request);
        PropertyInfoResponse property = resolveProperty(request);
        LocalDate startDate = resolveStartDate(request);
        LocalDate endDate = resolveEndDate(request);
        int durationMonths = resolveDurationMonths(request);
        Long resolvedUserId = resolveUserId(role, userId, request.getUserId());
        preventDuplicateBooking(resolvedUserId, property.getPropertyId(), startDate, endDate, id);
        validateAvailability(property.getPropertyId(), startDate, endDate, id, true);
        Long previousPropertyId = booking.getPropertyId();

        booking.setUserId(resolvedUserId);
        booking.setOwnerId(property.getOwnerId());
        booking.setPropertyId(property.getPropertyId());
        booking.setPropertyTitle(property.getTitle());
        booking.setDate(startDate);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setDurationMonths(durationMonths);
        booking.setMonthlyRent(property.getPrice());
        booking.setTotalAmount(calculateTotalAmount(property.getPrice(), durationMonths));
        if ("ADMIN".equalsIgnoreCase(role)) {
            booking.setStatus(normalizeStatus(request.getStatus()));
        }

        Booking savedBooking = bookingRepository.save(booking);
        if (previousPropertyId != null && !previousPropertyId.equals(savedBooking.getPropertyId())) {
            refreshPropertyBookingStatus(previousPropertyId);
        }
        refreshPropertyBookingStatusAfterChange(savedBooking);
        BookingResponse response = mapToResponse(savedBooking);
        sendNotification("BOOKING_UPDATED", savedBooking, resolveTenantEmail(savedBooking, email));
        bookingStreamService.publishUpdate("UPDATED", response);
        return response;
    }

    public BookingResponse updateStatus(Long id, String status, String role, Long userId, String email) {
        requireOwnerOrAdmin(role);
        Booking booking = findBooking(id);
        ensureBookingAccess(booking, role, userId);
        String normalizedStatus = normalizeStatus(status);
        if (BLOCKING_STATUSES.contains(normalizedStatus)) {
            validateAvailability(booking.getPropertyId(), bookingStartDate(booking), bookingEndDate(booking), booking.getId(), false);
        }
        booking.setStatus(normalizedStatus);
        Booking savedBooking = bookingRepository.save(booking);
        try {
            refreshPropertyBookingStatus(savedBooking.getPropertyId());
        } catch (ResponseStatusException ignored) {
            // The booking decision should remain saved even if property-service is temporarily unavailable.
        }
        BookingResponse response = mapToResponse(savedBooking);
        try {
            sendNotification("BOOKING_STATUS_CHANGED", savedBooking, resolveTenantEmail(savedBooking, email));
        } catch (Exception ignored) {
            // Notifications are best-effort and should not block owner confirmation.
        }
        bookingStreamService.publishUpdate("STATUS_CHANGED", response);
        return response;
    }

    public void delete(Long id, String role, Long userId) {
        requireTenantOrAdmin(role);
        Booking booking = findBooking(id);
        ensureBookingAccess(booking, role, userId);
        BookingResponse response = mapToResponse(booking);
        bookingRepository.delete(booking);
        refreshPropertyBookingStatus(booking.getPropertyId());
        bookingStreamService.publishUpdate("DELETED", response);
    }

    private void validateAvailability(Long propertyId, LocalDate startDate, LocalDate endDate, Long currentBookingId,
                                      boolean trustOpenPropertyFlag) {
        validateStayDates(startDate, endDate);
        if (trustOpenPropertyFlag) {
            PropertyInfoResponse property = propertyClient.getProperty(propertyId);
            if (!property.isBooked() && property.getCurrentBookingId() == null) {
                return;
            }
        }
        if (hasBlockingOverlap(propertyId, startDate, endDate, currentBookingId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Property is already booked for the selected stay dates");
        }
    }

    private boolean hasBlockingOverlap(Long propertyId, LocalDate startDate, LocalDate endDate, Long currentBookingId) {
        for (Booking existing : bookingRepository.findByPropertyId(propertyId)) {
            if (!BLOCKING_STATUSES.contains(existing.getStatus())
                    || (currentBookingId != null && existing.getId().equals(currentBookingId))) {
                continue;
            }
            LocalDate existingStart = bookingStartDate(existing);
            LocalDate existingEnd = bookingEndDate(existing);
            if (existingStart == null || existingEnd == null) {
                continue;
            }
            if (!startDate.isAfter(existingEnd) && !endDate.isBefore(existingStart)) {
                return true;
            }
        }
        return false;
    }

    private void preventDuplicateBooking(Long userId, Long propertyId, LocalDate startDate, LocalDate endDate,
                                         Long currentBookingId) {
        for (Booking existing : bookingRepository.findByUserId(userId)) {
            if (!propertyId.equals(existing.getPropertyId())
                    || !DUPLICATE_GUARD_STATUSES.contains(existing.getStatus())
                    || (currentBookingId != null && existing.getId().equals(currentBookingId))) {
                continue;
            }
            LocalDate existingStart = bookingStartDate(existing);
            LocalDate existingEnd = bookingEndDate(existing);
            if (existingStart == null || existingEnd == null) {
                continue;
            }
            if (!startDate.isAfter(existingEnd) && !endDate.isBefore(existingStart)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "You already have a booking request for this property and date");
            }
        }
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }

    private void requireTenantOrAdmin(String role) {
        if (!"TENANT".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tenant or admin access required");
        }
    }

    private void requireOwnerOrAdmin(String role) {
        if (!"OWNER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Owner or admin access required");
        }
    }

    private Long resolveUserId(String role, Long userId, Long requestedUserId) {
        if ("TENANT".equalsIgnoreCase(role)) {
            return userId;
        }
        return requestedUserId != null ? requestedUserId : userId;
    }

    private void ensureBookingAccess(Booking booking, String role, Long userId) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return;
        }
        if ("OWNER".equalsIgnoreCase(role)) {
            if (!booking.getOwnerId().equals(userId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can access only bookings for your properties");
            }
            return;
        }
        if (!booking.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can access only your own bookings");
        }
    }

    private Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private String normalizeStatus(String status) {
        return status == null || status.isBlank() ? "PENDING" : status.toUpperCase();
    }

    private BookingResponse mapToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setUserId(booking.getUserId());
        response.setOwnerId(booking.getOwnerId());
        response.setPropertyId(booking.getPropertyId());
        response.setPropertyTitle(booking.getPropertyTitle());
        response.setDate(bookingStartDate(booking));
        response.setStartDate(bookingStartDate(booking));
        response.setEndDate(bookingEndDate(booking));
        response.setDurationMonths(bookingDurationMonths(booking));
        BigDecimal monthlyRent = resolveMonthlyRent(booking);
        response.setMonthlyRent(monthlyRent);
        response.setTotalAmount(resolveTotalAmount(booking, monthlyRent));
        response.setStatus(booking.getStatus());
        return response;
    }

    private void sendNotification(String type, Booking booking, String email) {
        if (!isValidEmail(email)) {
            return;
        }
        NotificationRequest request = new NotificationRequest();
        request.setType(type);
        request.setRecipient(email.trim());
        request.setMessage("Booking " + booking.getId() + " for " + booking.getPropertyTitle()
                + " from " + bookingStartDate(booking) + " to " + bookingEndDate(booking)
                + " is " + booking.getStatus() + ".");
        notificationClient.sendNotification(request);
    }

    private void sendBookingCreatedNotifications(Booking booking, String tenantEmail) {
        String resolvedTenantEmail = resolveTenantEmail(booking, tenantEmail);
        if (isValidEmail(resolvedTenantEmail)) {
            NotificationRequest tenantRequest = new NotificationRequest();
            tenantRequest.setType("BOOKING_CREATED");
            tenantRequest.setRecipient(resolvedTenantEmail.trim());
            tenantRequest.setMessage("Your booking request was created. Property: " + booking.getPropertyTitle()
                    + ". Stay: " + bookingStartDate(booking) + " to " + bookingEndDate(booking)
                    + ". Booking ID: " + booking.getId()
                    + ". Status: " + booking.getStatus() + ".");
            notificationClient.sendNotification(tenantRequest);
        }

        userClient.getUser(booking.getOwnerId()).ifPresent(owner -> {
            if (!isValidEmail(owner.getEmail())) {
                return;
            }
            NotificationRequest ownerRequest = new NotificationRequest();
            ownerRequest.setType("BOOKING_RECEIVED");
            ownerRequest.setRecipient(owner.getEmail().trim());
            ownerRequest.setMessage("You received a new booking request. Property: " + booking.getPropertyTitle()
                    + ". Stay: " + bookingStartDate(booking) + " to " + bookingEndDate(booking)
                    + ". Booking ID: " + booking.getId()
                    + ". Status: " + booking.getStatus() + ".");
            notificationClient.sendNotification(ownerRequest);
        });
    }

    private String resolveTenantEmail(Booking booking, String email) {
        if (isValidEmail(email)) {
            return email;
        }
        return userClient.getUser(booking.getUserId())
                .map(UserInfoResponse::getEmail)
                .filter(this::isValidEmail)
                .orElse(null);
    }

    private boolean isValidEmail(String email) {
        return email != null && !email.isBlank() && email.contains("@");
    }

    private void validateBookingRequest(BookingRequest request) {
        if (resolveStartDate(request) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking start date is required");
        }
        if (request.getPropertyId() == null
                && (request.getPropertyName() == null || request.getPropertyName().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Property id or property name is required");
        }
    }

    private LocalDate resolveStartDate(BookingRequest request) {
        return request.getStartDate() != null ? request.getStartDate() : request.getDate();
    }

    private LocalDate resolveEndDate(BookingRequest request) {
        LocalDate startDate = resolveStartDate(request);
        if (request.getDurationMonths() != null) {
            return startDate.plusMonths(resolveDurationMonths(request)).minusDays(1);
        }
        return request.getEndDate() != null ? request.getEndDate() : startDate;
    }

    private int resolveDurationMonths(BookingRequest request) {
        if (request.getDurationMonths() != null) {
            if (request.getDurationMonths() < 1 || request.getDurationMonths() > 60) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a rental duration between 1 and 60 months");
            }
            return request.getDurationMonths();
        }
        LocalDate startDate = resolveStartDate(request);
        LocalDate endDate = request.getEndDate() != null ? request.getEndDate() : startDate;
        int months = Math.max(1, (endDate.getYear() - startDate.getYear()) * 12 + endDate.getMonthValue() - startDate.getMonthValue() + 1);
        return months;
    }

    private BigDecimal calculateTotalAmount(BigDecimal monthlyRent, int durationMonths) {
        if (monthlyRent == null) {
            return BigDecimal.ZERO;
        }
        return monthlyRent.multiply(BigDecimal.valueOf(durationMonths));
    }

    private BigDecimal resolveMonthlyRent(Booking booking) {
        if (booking.getMonthlyRent() != null && booking.getMonthlyRent().compareTo(BigDecimal.ZERO) > 0) {
            return booking.getMonthlyRent();
        }
        if (booking.getPropertyId() == null) {
            return BigDecimal.ZERO;
        }
        try {
            PropertyInfoResponse property = propertyClient.getProperty(booking.getPropertyId());
            return property.getPrice() != null ? property.getPrice() : BigDecimal.ZERO;
        } catch (Exception ignored) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal resolveTotalAmount(Booking booking, BigDecimal monthlyRent) {
        if (booking.getTotalAmount() != null && booking.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            return booking.getTotalAmount();
        }
        return calculateTotalAmount(monthlyRent, bookingDurationMonths(booking));
    }

    private LocalDate bookingStartDate(Booking booking) {
        return booking.getStartDate() != null ? booking.getStartDate() : booking.getDate();
    }

    private LocalDate bookingEndDate(Booking booking) {
        return booking.getEndDate() != null ? booking.getEndDate() : bookingStartDate(booking);
    }

    private int bookingDurationMonths(Booking booking) {
        if (booking.getDurationMonths() != null) {
            return booking.getDurationMonths();
        }
        LocalDate startDate = bookingStartDate(booking);
        LocalDate endDate = bookingEndDate(booking);
        return Math.max(1, (endDate.getYear() - startDate.getYear()) * 12 + endDate.getMonthValue() - startDate.getMonthValue() + 1);
    }

    private void validateStayDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking start date is required");
        }
        if (endDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking end date is required");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking date cannot be in the past");
        }
        if (endDate.isBefore(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking end date must be on or after start date");
        }
    }

    private PropertyInfoResponse resolveProperty(BookingRequest request) {
        if (request.getPropertyId() != null) {
            return propertyClient.getProperty(request.getPropertyId());
        }
        return propertyClient.getPropertyByTitle(request.getPropertyName().trim());
    }

    private void refreshPropertyBookingStatus(Long propertyId) {
        Booking blockedBooking = null;
        for (Booking existing : bookingRepository.findByPropertyId(propertyId)) {
            if (isActiveBlockingBooking(existing)) {
                blockedBooking = existing;
                break;
            }
        }

        boolean blocked = blockedBooking != null;
        propertyClient.updateBookingStatus(
                propertyId,
                blocked,
                blocked ? blockedBooking.getId() : null,
                blocked ? blockedBooking.getUserId() : null);
    }

    private void refreshPropertyBookingStatusAfterChange(Booking booking) {
        if (booking == null || booking.getPropertyId() == null) {
            return;
        }
        refreshPropertyBookingStatus(booking.getPropertyId());
    }

    private boolean isActiveBlockingBooking(Booking booking) {
        return booking != null
                && BLOCKING_STATUSES.contains(booking.getStatus())
                && !bookingEndDate(booking).isBefore(LocalDate.now());
    }
}
