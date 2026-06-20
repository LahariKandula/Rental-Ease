package com.rentease.payment.service;

import com.rentease.payment.client.BookingClient;
import com.rentease.payment.client.NotificationClient;
import com.rentease.payment.dto.BookingInfoResponse;
import com.rentease.payment.dto.NotificationRequest;
import com.rentease.payment.dto.PaymentRequest;
import com.rentease.payment.dto.PaymentResponse;
import com.rentease.payment.dto.RazorpayPaymentConfirmRequest;
import com.rentease.payment.entity.Payment;
import com.rentease.payment.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private NotificationClient notificationClient;

    @Autowired
    private BookingClient bookingClient;

    @Autowired
    private PaymentGatewayService paymentGatewayService;

    @Autowired
    private ObjectMapper objectMapper;

    public PaymentResponse create(PaymentRequest request, String role, Long userId, String email) {
        requireTenantOrAdmin(role);
        BookingInfoResponse booking = bookingClient.getBooking(request.getBookingId());
        Long resolvedUserId = resolveUserId(role, userId, request.getUserId());
        if ("TENANT".equalsIgnoreCase(role) && !resolvedUserId.equals(booking.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can pay only for your own booking");
        }
        Payment existingPayment = findReusablePayment(request.getBookingId());
        if (existingPayment != null) {
            return mapToResponse(existingPayment);
        }
        BigDecimal payableAmount = resolvePayableAmount(request, booking);
        String paymentMethod = normalizePaymentMethod(request.getPaymentMethod());

        String transactionId = "REN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        PaymentGatewayService.GatewayInitResult gatewayResult = paymentGatewayService.initializePayment(
                transactionId,
                payableAmount,
                request.getCurrency(),
                request.getBookingId(),
                resolvedUserId,
                email);

        Payment payment = new Payment();
        payment.setUserId(resolvedUserId);
        payment.setOwnerId(booking.getOwnerId());
        payment.setPayerEmail(email);
        payment.setBookingId(request.getBookingId());
        payment.setPropertyId(booking.getPropertyId());
        payment.setPropertyTitle(booking.getPropertyTitle());
        payment.setAmount(payableAmount);
        payment.setCurrency(gatewayResult.getCurrency());
        payment.setGatewayProvider(gatewayResult.getGatewayProvider());
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(gatewayResult.getStatus());
        payment.setTransactionId(transactionId);
        payment.setProviderReference(gatewayResult.getProviderReference());
        payment.setCheckoutUrl(gatewayResult.getCheckoutUrl());
        payment.setClientSecret(gatewayResult.getClientSecret());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        updateNextDueDate(payment);

        Payment savedPayment = paymentRepository.save(payment);
        sendNotification("PAYMENT_" + savedPayment.getStatus(), savedPayment, email);
        return mapToResponse(savedPayment);
    }

    public PaymentResponse updateStatus(Long id, String status, String providerReference, String role, String email) {
        requireAdmin(role);
        Payment payment = findPayment(id);
        payment.setStatus(status);
        payment.setProviderReference(providerReference);
        payment.setUpdatedAt(LocalDateTime.now());
        updateNextDueDate(payment);

        Payment savedPayment = paymentRepository.save(payment);
        sendNotification("PAYMENT_" + status, savedPayment, email);
        return mapToResponse(savedPayment);
    }

    public PaymentResponse confirmRazorpayPayment(Long id, RazorpayPaymentConfirmRequest request,
                                                  String role, Long userId, String email) {
        Payment payment = findPayment(id);
        ensurePaymentAccess(payment, role, userId);
        if (!"RAZORPAY".equalsIgnoreCase(payment.getGatewayProvider())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This payment was not created through Razorpay");
        }
        if (!request.getRazorpayOrderId().equals(payment.getProviderReference())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Razorpay order does not match this payment");
        }
        if (!paymentGatewayService.verifyRazorpayCheckoutSignature(
                request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Razorpay payment verification failed");
        }

        payment.setStatus("SUCCESS");
        payment.setProviderReference(request.getRazorpayPaymentId());
        payment.setUpdatedAt(LocalDateTime.now());
        updateNextDueDate(payment);
        Payment saved = paymentRepository.save(payment);
        sendNotification("PAYMENT_SUCCESS", saved, email);
        return mapToResponse(saved);
    }

    public PaymentResponse handleStripeWebhook(String payload, String signatureHeader) {
        if (!paymentGatewayService.verifyStripeSignature(payload, signatureHeader)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Stripe webhook signature");
        }

        String eventType = extractJsonValue(payload, "\"type\":\"", "\"");
        String paymentIntentId = extractJsonValue(payload, "\"id\":\"pi_", "\"");
        if (paymentIntentId != null) {
            paymentIntentId = "pi_" + paymentIntentId;
        }

        Payment payment = findByProviderReference(paymentIntentId);
        if (eventType == null || payment == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported Stripe webhook payload");
        }

        if ("payment_intent.succeeded".equals(eventType)) {
            payment.setStatus("SUCCESS");
        } else if ("payment_intent.processing".equals(eventType)) {
            payment.setStatus("PROCESSING");
        } else if ("payment_intent.payment_failed".equals(eventType)) {
            payment.setStatus("FAILED");
        }

        payment.setUpdatedAt(LocalDateTime.now());
        updateNextDueDate(payment);
        Payment saved = paymentRepository.save(payment);
        sendNotification("PAYMENT_" + saved.getStatus(), saved, "system@stripe");
        return mapToResponse(saved);
    }

    public PaymentResponse handleRazorpayWebhook(String payload, String signatureHeader) {
        if (!paymentGatewayService.verifyRazorpaySignature(payload, signatureHeader)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Razorpay webhook signature");
        }

        Map<String, Object> body;
        try {
            body = objectMapper.readValue(payload, Map.class);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Razorpay webhook payload");
        }

        String event = String.valueOf(body.get("event"));
        String orderId = extractNested(body, "payload", "payment", "entity", "order_id");

        Payment payment = findByProviderReference(orderId);
        if (payment == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown Razorpay order");
        }

        if ("payment.captured".equalsIgnoreCase(event) || "order.paid".equalsIgnoreCase(event)) {
            payment.setStatus("SUCCESS");
        } else if ("payment.failed".equalsIgnoreCase(event)) {
            payment.setStatus("FAILED");
        }

        payment.setUpdatedAt(LocalDateTime.now());
        updateNextDueDate(payment);
        Payment saved = paymentRepository.save(payment);
        sendNotification("PAYMENT_" + saved.getStatus(), saved, "system@razorpay");
        return mapToResponse(saved);
    }

    public List<PaymentResponse> getAll(String role) {
        requireAdmin(role);
        repairMissingOwnerLinks();
        List<PaymentResponse> responses = new ArrayList<>();
        for (Payment payment : paymentRepository.findAll()) {
            responses.add(mapToResponse(payment));
        }
        return responses;
    }

    public List<PaymentResponse> getMyPayments(Long userId) {
        repairMissingOwnerLinks();
        List<PaymentResponse> responses = new ArrayList<>();
        for (Payment payment : paymentRepository.findByUserId(userId)) {
            responses.add(mapToResponse(payment));
        }
        return responses;
    }

    public List<PaymentResponse> getOwnerPayments(String role, Long ownerId) {
        requireOwnerOrAdmin(role);
        repairMissingOwnerLinks();
        List<PaymentResponse> responses = new ArrayList<>();
        for (Payment payment : paymentRepository.findByOwnerId(ownerId)) {
            responses.add(mapToResponse(payment));
        }
        return responses;
    }

    public List<PaymentResponse> getByBookingId(Long bookingId, String role, Long userId) {
        repairMissingOwnerLinks();
        List<PaymentResponse> responses = new ArrayList<>();
        for (Payment payment : paymentRepository.findByBookingId(bookingId)) {
            ensurePaymentAccess(payment, role, userId);
            responses.add(mapToResponse(payment));
        }
        return responses;
    }

    public PaymentResponse getByTransactionId(String transactionId, String role, Long userId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId);
        if (payment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
        }
        ensurePaymentAccess(payment, role, userId);
        return mapToResponse(payment);
    }

    public PaymentResponse getById(Long id, String role, Long userId) {
        Payment payment = findPayment(id);
        ensurePaymentAccess(payment, role, userId);
        return mapToResponse(payment);
    }

    public void delete(Long id, String role, Long userId) {
        requireTenantOrAdmin(role);
        Payment payment = findPayment(id);
        ensurePaymentAccess(payment, role, userId);
        paymentRepository.delete(payment);
    }

    public void sendDuePaymentReminders() {
        repairMissingOwnerLinks();
        LocalDateTime now = LocalDateTime.now();
        for (Payment payment : paymentRepository.findAll()) {
            if (!"SUCCESS".equalsIgnoreCase(payment.getStatus())
                    || payment.isDueReminderSent()
                    || payment.getNextPaymentDueAt() == null
                    || payment.getNextPaymentDueAt().isAfter(now)
                    || payment.getPayerEmail() == null
                    || payment.getPayerEmail().isBlank()) {
                continue;
            }

            try {
                BookingInfoResponse booking = bookingClient.getBooking(payment.getBookingId());
                if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
                    payment.setDueReminderSent(true);
                    paymentRepository.save(payment);
                    continue;
                }
            } catch (Exception ignored) {
                continue;
            }

            NotificationRequest request = new NotificationRequest();
            request.setType("PAYMENT_DUE");
            request.setRecipient(payment.getPayerEmail());
            request.setMessage(payment.getPropertyTitle() + " payment needs to be done. Booking ID: "
                    + payment.getBookingId() + ". Amount: " + payment.getCurrency() + " " + payment.getAmount()
                    + ". Due date: " + payment.getNextPaymentDueAt().toLocalDate() + ".");
            notificationClient.sendNotification(request);

            payment.setDueReminderSent(true);
            paymentRepository.save(payment);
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

    private void ensurePaymentAccess(Payment payment, String role, Long userId) {
        if (!"ADMIN".equalsIgnoreCase(role) && !payment.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can access only your own payments");
        }
    }

    private Payment findPayment(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    private Payment findByProviderReference(String providerReference) {
        if (providerReference == null) {
            return null;
        }
        for (Payment payment : paymentRepository.findAll()) {
            if (providerReference.equals(payment.getProviderReference())) {
                return payment;
            }
        }
        return null;
    }

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setUserId(payment.getUserId());
        response.setOwnerId(payment.getOwnerId());
        response.setPayerEmail(payment.getPayerEmail());
        response.setBookingId(payment.getBookingId());
        response.setPropertyId(payment.getPropertyId());
        response.setPropertyTitle(payment.getPropertyTitle());
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setGatewayProvider(payment.getGatewayProvider());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setStatus(payment.getStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setProviderReference(payment.getProviderReference());
        response.setCheckoutUrl(payment.getCheckoutUrl());
        response.setClientSecret(payment.getClientSecret());
        response.setNextPaymentDueAt(payment.getNextPaymentDueAt());
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());
        return response;
    }

    private void sendNotification(String type, Payment payment, String email) {
        try {
            NotificationRequest request = new NotificationRequest();
            request.setType(type);
            request.setRecipient(email);
            request.setMessage("Payment " + payment.getTransactionId()
                    + " for property " + payment.getPropertyTitle() + " is " + payment.getStatus());
            notificationClient.sendNotification(request);
        } catch (Exception ignored) {
            // Payment status changes must not fail if notifications are temporarily unavailable.
        }
    }

    private void ensurePaymentIsDue(Long bookingId) {
        latestSuccessfulPayment(bookingId).ifPresent(payment -> {
            LocalDateTime paymentDate = payment.getUpdatedAt() != null
                    ? payment.getUpdatedAt()
                    : payment.getCreatedAt() != null ? payment.getCreatedAt() : LocalDateTime.now();
            LocalDateTime dueAt = payment.getNextPaymentDueAt() != null
                    ? payment.getNextPaymentDueAt()
                    : paymentDate.plusMonths(1);
            if (dueAt.isAfter(LocalDateTime.now())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Payment already completed. Next rent payment is due on " + dueAt.toLocalDate() + ".");
            }
        });
    }

    private Payment findReusablePayment(Long bookingId) {
        for (Payment payment : paymentRepository.findByBookingId(bookingId)) {
            if ("INITIATED".equalsIgnoreCase(payment.getStatus())
                    || "PROCESSING".equalsIgnoreCase(payment.getStatus())) {
                return payment;
            }
        }
        return latestSuccessfulPayment(bookingId).filter(payment -> {
            LocalDateTime paymentDate = payment.getUpdatedAt() != null
                    ? payment.getUpdatedAt()
                    : payment.getCreatedAt() != null ? payment.getCreatedAt() : LocalDateTime.now();
            LocalDateTime dueAt = payment.getNextPaymentDueAt() != null
                    ? payment.getNextPaymentDueAt()
                    : paymentDate.plusMonths(1);
            return dueAt.isAfter(LocalDateTime.now());
        }).orElse(null);
    }

    private BigDecimal resolvePayableAmount(PaymentRequest request, BookingInfoResponse booking) {
        BigDecimal amount = booking.getTotalAmount();
        if ((amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
                && booking.getMonthlyRent() != null
                && booking.getMonthlyRent().compareTo(BigDecimal.ZERO) > 0) {
            int months = booking.getDurationMonths() != null && booking.getDurationMonths() > 0
                    ? booking.getDurationMonths()
                    : 1;
            amount = booking.getMonthlyRent().multiply(BigDecimal.valueOf(months));
        }
        if ((amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) && request.getAmount() != null) {
            amount = request.getAmount();
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            amount = BigDecimal.ONE;
        }
        return amount;
    }

    private String normalizePaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            return "UPI";
        }
        return paymentMethod.trim().toUpperCase();
    }

    private java.util.Optional<Payment> latestSuccessfulPayment(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId).stream()
                .filter(payment -> "SUCCESS".equalsIgnoreCase(payment.getStatus()))
                .max(Comparator.comparing(payment -> payment.getUpdatedAt() != null
                        ? payment.getUpdatedAt()
                        : payment.getCreatedAt() != null ? payment.getCreatedAt() : LocalDateTime.MIN));
    }

    private void updateNextDueDate(Payment payment) {
        if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
            LocalDateTime baseDate = payment.getUpdatedAt() != null ? payment.getUpdatedAt() : LocalDateTime.now();
            payment.setNextPaymentDueAt(baseDate.plusMonths(1));
            payment.setDueReminderSent(false);
        } else {
            payment.setNextPaymentDueAt(null);
            payment.setDueReminderSent(false);
        }
    }

    private void repairMissingOwnerLinks() {
        for (Payment payment : paymentRepository.findByOwnerIdIsNull()) {
            if (payment.getBookingId() == null) {
                continue;
            }
            try {
                BookingInfoResponse booking = bookingClient.getBooking(payment.getBookingId());
                boolean changed = false;
                if (payment.getOwnerId() == null && booking.getOwnerId() != null) {
                    payment.setOwnerId(booking.getOwnerId());
                    changed = true;
                }
                if (payment.getPropertyId() == null && booking.getPropertyId() != null) {
                    payment.setPropertyId(booking.getPropertyId());
                    changed = true;
                }
                if ((payment.getPropertyTitle() == null || payment.getPropertyTitle().isBlank())
                        && booking.getPropertyTitle() != null) {
                    payment.setPropertyTitle(booking.getPropertyTitle());
                    changed = true;
                }
                if (changed) {
                    paymentRepository.save(payment);
                }
            } catch (Exception ignored) {
                // Keep the payment visible to admins; retry repair on the next read.
            }
        }
    }

    private String extractJsonValue(String payload, String prefix, String suffix) {
        int start = payload.indexOf(prefix);
        if (start < 0) {
            return null;
        }
        start += prefix.length();
        int end = payload.indexOf(suffix, start);
        if (end < 0) {
            return null;
        }
        return payload.substring(start, end);
    }

    @SuppressWarnings("unchecked")
    private String extractNested(Map<String, Object> map, String... keys) {
        Object current = map;
        for (String key : keys) {
            if (!(current instanceof Map<?, ?> currentMap)) {
                return null;
            }
            current = currentMap.get(key);
        }
        return current == null ? null : String.valueOf(current);
    }
}
