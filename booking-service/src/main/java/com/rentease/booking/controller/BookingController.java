package com.rentease.booking.controller;

import com.rentease.booking.dto.BookingCalendarResponse;
import com.rentease.booking.dto.BookingConflictResponse;
import com.rentease.booking.dto.BookingRequest;
import com.rentease.booking.dto.BookingResponse;
import com.rentease.booking.dto.BookingStatusUpdateRequest;
import com.rentease.booking.dto.ChatMessageRequest;
import com.rentease.booking.dto.ChatMessageResponse;
import com.rentease.booking.service.BookingChatService;
import com.rentease.booking.service.BookingService;
import jakarta.validation.Valid;
import java.time.LocalDate;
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
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingChatService bookingChatService;

    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody BookingRequest request,
                                                  @RequestHeader("X-Auth-Role") String role,
                                                  @RequestHeader("X-Auth-User-Id") Long userId,
                                                  @RequestHeader(value = "X-Auth-User", required = false) String email) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(request, role, userId, email));
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAll(@RequestParam(required = false) Long userId,
                                                        @RequestParam(required = false) String status,
                                                        @RequestHeader("X-Auth-Role") String role) {
        return ResponseEntity.ok(bookingService.getAll(role, userId, status));
    }

    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(@RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(bookingService.getByUserId(userId));
    }

    @GetMapping("/owner/my")
    public ResponseEntity<List<BookingResponse>> getOwnerBookings(@RequestHeader("X-Auth-Role") String role,
                                                                  @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(bookingService.getOwnerBookings(role, userId));
    }

    @GetMapping("/availability")
    public ResponseEntity<BookingConflictResponse> checkAvailability(@RequestParam Long propertyId,
                                                                     @RequestParam String date,
                                                                     @RequestParam(required = false) String endDate) {
        LocalDate start = LocalDate.parse(date);
        LocalDate end = endDate == null || endDate.isBlank() ? start : LocalDate.parse(endDate);
        return ResponseEntity.ok(bookingService.checkAvailability(propertyId, start, end));
    }

    public ResponseEntity<BookingConflictResponse> checkAvailability(Long propertyId, String date) {
        return checkAvailability(propertyId, date, null);
    }

    @GetMapping("/calendar/{propertyId}")
    public ResponseEntity<List<BookingCalendarResponse>> getCalendar(@PathVariable Long propertyId) {
        return ResponseEntity.ok(bookingService.getCalendar(propertyId));
    }

    @PostMapping("/repair-property-statuses")
    public ResponseEntity<String> repairPropertyStatuses(@RequestHeader("X-Auth-Role") String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Admin access required");
        }
        int repairedCount = bookingService.repairPropertyBookingStatuses();
        return ResponseEntity.ok("Repaired booking status for " + repairedCount + " properties");
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getById(@PathVariable Long id,
                                                   @RequestHeader("X-Auth-Role") String role,
                                                   @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(bookingService.getById(id, role, userId));
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(@PathVariable Long id,
                                                                 @RequestHeader("X-Auth-Role") String role,
                                                                 @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(bookingChatService.getMessages(id, role, userId));
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<ChatMessageResponse> sendMessage(@PathVariable Long id,
                                                           @Valid @RequestBody ChatMessageRequest request,
                                                           @RequestHeader("X-Auth-Role") String role,
                                                           @RequestHeader("X-Auth-User-Id") Long userId,
                                                           @RequestHeader(value = "X-Auth-User", required = false) String email) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingChatService.sendMessage(id, request, role, userId, email));
    }

    @GetMapping("/internal/{id}")
    public ResponseEntity<BookingResponse> getInternalById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getInternalById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody BookingRequest request,
                                                  @RequestHeader("X-Auth-Role") String role,
                                                  @RequestHeader("X-Auth-User-Id") Long userId,
                                                  @RequestHeader(value = "X-Auth-User", required = false) String email) {
        return ResponseEntity.ok(bookingService.update(id, request, role, userId, email));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<BookingResponse> updateStatus(@PathVariable Long id,
                                                        @Valid @RequestBody BookingStatusUpdateRequest request,
                                                        @RequestHeader("X-Auth-Role") String role,
                                                        @RequestHeader("X-Auth-User-Id") Long userId,
                                                        @RequestHeader(value = "X-Auth-User", required = false) String email) {
        return ResponseEntity.ok(bookingService.updateStatus(id, request.getStatus(), role, userId, email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestHeader("X-Auth-Role") String role,
                                       @RequestHeader("X-Auth-User-Id") Long userId) {
        bookingService.delete(id, role, userId);
        return ResponseEntity.noContent().build();
    }
}
