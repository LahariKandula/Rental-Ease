package com.rentease.payment.controller;

import com.rentease.payment.dto.PaymentRequest;
import com.rentease.payment.dto.PaymentResponse;
import com.rentease.payment.dto.PaymentStatusUpdateRequest;
import com.rentease.payment.dto.RazorpayPaymentConfirmRequest;
import com.rentease.payment.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@RequestBody PaymentRequest request,
                                                  @RequestHeader("X-Auth-Role") String role,
                                                  @RequestHeader("X-Auth-User-Id") Long userId,
                                                  @RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.create(request, role, userId, email));
    }

    @PostMapping(value = "/webhooks/stripe", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PaymentResponse> handleStripeWebhook(@RequestBody String payload,
                                                               @RequestHeader("Stripe-Signature") String signature) {
        return ResponseEntity.ok(paymentService.handleStripeWebhook(payload, signature));
    }

    @PostMapping(value = "/webhooks/razorpay", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PaymentResponse> handleRazorpayWebhook(@RequestBody String payload,
                                                                 @RequestHeader("X-Razorpay-Signature") String signature) {
        return ResponseEntity.ok(paymentService.handleRazorpayWebhook(payload, signature));
    }

    @PostMapping("/{id}/razorpay/confirm")
    public ResponseEntity<PaymentResponse> confirmRazorpayPayment(@PathVariable Long id,
                                                                  @Valid @RequestBody RazorpayPaymentConfirmRequest request,
                                                                  @RequestHeader("X-Auth-Role") String role,
                                                                  @RequestHeader("X-Auth-User-Id") Long userId,
                                                                  @RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.ok(paymentService.confirmRazorpayPayment(id, request, role, userId, email));
    }

    @PutMapping("/{id}/process")
    public ResponseEntity<PaymentResponse> markProcessing(@PathVariable Long id,
                                                          @Valid @RequestBody PaymentStatusUpdateRequest request,
                                                          @RequestHeader("X-Auth-Role") String role,
                                                          @RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.ok(paymentService.updateStatus(id, "PROCESSING", request.getProviderReference(), role, email));
    }

    @PutMapping("/{id}/success")
    public ResponseEntity<PaymentResponse> markSuccess(@PathVariable Long id,
                                                       @Valid @RequestBody PaymentStatusUpdateRequest request,
                                                       @RequestHeader("X-Auth-Role") String role,
                                                       @RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.ok(paymentService.updateStatus(id, "SUCCESS", request.getProviderReference(), role, email));
    }

    @PutMapping("/{id}/fail")
    public ResponseEntity<PaymentResponse> markFailed(@PathVariable Long id,
                                                      @Valid @RequestBody PaymentStatusUpdateRequest request,
                                                      @RequestHeader("X-Auth-Role") String role,
                                                      @RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.ok(paymentService.updateStatus(id, "FAILED", request.getProviderReference(), role, email));
    }

    @PutMapping("/{id}/refund")
    public ResponseEntity<PaymentResponse> refund(@PathVariable Long id,
                                                  @Valid @RequestBody PaymentStatusUpdateRequest request,
                                                  @RequestHeader("X-Auth-Role") String role,
                                                  @RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.ok(paymentService.updateStatus(id, "REFUNDED", request.getProviderReference(), role, email));
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAll(@RequestHeader("X-Auth-Role") String role) {
        return ResponseEntity.ok(paymentService.getAll(role));
    }

    @GetMapping("/my")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(@RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(paymentService.getMyPayments(userId));
    }

    @GetMapping("/owner/my")
    public ResponseEntity<List<PaymentResponse>> getOwnerPayments(@RequestHeader("X-Auth-Role") String role,
                                                                  @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(paymentService.getOwnerPayments(role, userId));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<PaymentResponse>> getByBooking(@PathVariable Long bookingId,
                                                              @RequestHeader("X-Auth-Role") String role,
                                                              @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(paymentService.getByBookingId(bookingId, role, userId));
    }

    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<PaymentResponse> getByTransaction(@PathVariable String transactionId,
                                                            @RequestHeader("X-Auth-Role") String role,
                                                            @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(paymentService.getByTransactionId(transactionId, role, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getById(@PathVariable Long id,
                                                   @RequestHeader("X-Auth-Role") String role,
                                                   @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(paymentService.getById(id, role, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestHeader("X-Auth-Role") String role,
                                       @RequestHeader("X-Auth-User-Id") Long userId) {
        paymentService.delete(id, role, userId);
        return ResponseEntity.noContent().build();
    }
}
