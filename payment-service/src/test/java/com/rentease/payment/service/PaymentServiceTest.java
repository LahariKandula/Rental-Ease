package com.rentease.payment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentease.payment.client.BookingClient;
import com.rentease.payment.client.NotificationClient;
import com.rentease.payment.dto.BookingInfoResponse;
import com.rentease.payment.dto.PaymentRequest;
import com.rentease.payment.dto.RazorpayPaymentConfirmRequest;
import com.rentease.payment.entity.Payment;
import com.rentease.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private NotificationClient notificationClient;

    @Mock
    private BookingClient bookingClient;

    @Mock
    private PaymentGatewayService paymentGatewayService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void shouldCreatePaymentForTenant() {
        PaymentRequest request = new PaymentRequest();
        request.setUserId(99L);
        request.setBookingId(5L);
        request.setPaymentMethod("upi");

        PaymentGatewayService.GatewayInitResult gatewayResult = new PaymentGatewayService.GatewayInitResult();
        gatewayResult.setGatewayProvider("SIMULATION");
        gatewayResult.setProviderReference("SIM-1");
        gatewayResult.setCheckoutUrl("http://localhost/checkout");
        gatewayResult.setClientSecret("secret");
        gatewayResult.setStatus("SUCCESS");
        gatewayResult.setCurrency("INR");

        BookingInfoResponse booking = new BookingInfoResponse();
        booking.setId(5L);
        booking.setUserId(3L);
        booking.setOwnerId(7L);
        booking.setPropertyId(9L);
        booking.setPropertyTitle("Sea View");
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(BigDecimal.valueOf(25000));

        when(bookingClient.getBooking(5L)).thenReturn(booking);
        when(paymentRepository.findByBookingId(5L)).thenReturn(List.of());
        when(paymentGatewayService.initializePayment(any(), eq(BigDecimal.valueOf(25000)), isNull(),
                eq(5L), eq(3L), eq("tenant@test.com"))).thenReturn(gatewayResult);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(1L);
            payment.setCreatedAt(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());
            return payment;
        });

        var response = paymentService.create(request, "TENANT", 3L, "tenant@test.com");

        assertEquals(1L, response.getId());
        assertEquals(3L, response.getUserId());
        assertEquals(7L, response.getOwnerId());
        assertEquals(9L, response.getPropertyId());
        assertEquals("Sea View", response.getPropertyTitle());
        assertEquals("SIMULATION", response.getGatewayProvider());
        assertEquals("SUCCESS", response.getStatus());
        verify(notificationClient).sendNotification(any());
    }

    @Test
    void shouldUseAcceptedBookingTotal() {
        PaymentRequest request = new PaymentRequest();
        request.setBookingId(5L);
        request.setPaymentMethod("CARD");

        BookingInfoResponse booking = new BookingInfoResponse();
        booking.setId(5L);
        booking.setUserId(3L);
        booking.setOwnerId(7L);
        booking.setPropertyId(9L);
        booking.setPropertyTitle("Sea View");
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(BigDecimal.valueOf(50000));

        PaymentGatewayService.GatewayInitResult gatewayResult = new PaymentGatewayService.GatewayInitResult();
        gatewayResult.setGatewayProvider("SIMULATION");
        gatewayResult.setProviderReference("SIM-1");
        gatewayResult.setStatus("SUCCESS");
        gatewayResult.setCurrency("INR");

        when(bookingClient.getBooking(5L)).thenReturn(booking);
        when(paymentRepository.findByBookingId(5L)).thenReturn(List.of());
        when(paymentGatewayService.initializePayment(any(), eq(BigDecimal.valueOf(50000)), isNull(),
                eq(5L), eq(3L), eq("tenant@test.com"))).thenReturn(gatewayResult);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(1L);
            return payment;
        });

        var response = paymentService.create(request, "TENANT", 3L, "tenant@test.com");

        assertEquals(BigDecimal.valueOf(50000), response.getAmount());
    }

    @Test
    void shouldUpdateStatusForAdmin() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setStatus("INITIATED");

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = paymentService.updateStatus(1L, "SUCCESS", "ref-1", "ADMIN", "admin@test.com");

        assertEquals("SUCCESS", response.getStatus());
        assertEquals("ref-1", response.getProviderReference());
    }

    @Test
    void shouldConfirmRazorpayCheckoutForTenant() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setUserId(3L);
        payment.setGatewayProvider("RAZORPAY");
        payment.setProviderReference("order_1");
        payment.setStatus("INITIATED");
        RazorpayPaymentConfirmRequest request = new RazorpayPaymentConfirmRequest();
        request.setRazorpayPaymentId("pay_1");
        request.setRazorpayOrderId("order_1");
        request.setRazorpaySignature("sig_1");

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentGatewayService.verifyRazorpayCheckoutSignature("order_1", "pay_1", "sig_1")).thenReturn(true);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = paymentService.confirmRazorpayPayment(1L, request, "TENANT", 3L, "tenant@test.com");

        assertEquals("SUCCESS", response.getStatus());
        assertEquals("pay_1", response.getProviderReference());
    }

    @Test
    void shouldHandleStripeWebhook() {
        String payload = "{\"type\":\"payment_intent.succeeded\",\"data\":{\"object\":{\"id\":\"pi_12345\"}}}";
        Payment payment = new Payment(1L, 3L, 5L, 9L, 11L, "Sea View", BigDecimal.valueOf(1000), "INR", "STRIPE", "CARD", "INITIATED",
                "REN-1", "pi_12345", null, null, LocalDateTime.now(), LocalDateTime.now());

        when(paymentGatewayService.verifyStripeSignature(payload, "sig")).thenReturn(true);
        when(paymentRepository.findAll()).thenReturn(List.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = paymentService.handleStripeWebhook(payload, "sig");

        assertEquals("SUCCESS", response.getStatus());
        verify(notificationClient).sendNotification(any());
    }

    @Test
    void shouldRejectTenantPaymentForAnotherUsersBooking() {
        PaymentRequest request = new PaymentRequest();
        request.setBookingId(5L);
        request.setPaymentMethod("upi");

        BookingInfoResponse booking = new BookingInfoResponse();
        booking.setId(5L);
        booking.setUserId(8L);
        booking.setPropertyId(9L);
        booking.setPropertyTitle("Sea View");

        when(bookingClient.getBooking(5L)).thenReturn(booking);

        var exception = assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> paymentService.create(request, "TENANT", 3L, "tenant@test.com"));

        assertEquals(org.springframework.http.HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldReturnAllPaymentsForAdmin() {
        when(paymentRepository.findByOwnerIdIsNull()).thenReturn(List.of());
        when(paymentRepository.findAll()).thenReturn(List.of(payment(1L, 3L, 7L, "SUCCESS")));

        var responses = paymentService.getAll("ADMIN");

        assertEquals(1, responses.size());
        assertEquals("SUCCESS", responses.get(0).getStatus());
    }

    @Test
    void shouldReturnMyPayments() {
        when(paymentRepository.findByOwnerIdIsNull()).thenReturn(List.of());
        when(paymentRepository.findByUserId(3L)).thenReturn(List.of(payment(1L, 3L, 7L, "SUCCESS")));

        var responses = paymentService.getMyPayments(3L);

        assertEquals(3L, responses.get(0).getUserId());
    }

    @Test
    void shouldReturnOwnerPaymentsForOwner() {
        when(paymentRepository.findByOwnerIdIsNull()).thenReturn(List.of());
        when(paymentRepository.findByOwnerId(7L)).thenReturn(List.of(payment(1L, 3L, 7L, "SUCCESS")));

        var responses = paymentService.getOwnerPayments("OWNER", 7L);

        assertEquals(7L, responses.get(0).getOwnerId());
    }

    @Test
    void shouldReturnPaymentsByBookingIdWhenAccessible() {
        when(paymentRepository.findByOwnerIdIsNull()).thenReturn(List.of());
        when(paymentRepository.findByBookingId(5L)).thenReturn(List.of(payment(1L, 3L, 7L, "SUCCESS")));

        var responses = paymentService.getByBookingId(5L, "TENANT", 3L);

        assertEquals(1, responses.size());
    }

    @Test
    void shouldReturnPaymentByTransactionId() {
        Payment payment = payment(1L, 3L, 7L, "SUCCESS");
        payment.setTransactionId("REN-123");
        when(paymentRepository.findByTransactionId("REN-123")).thenReturn(payment);

        var response = paymentService.getByTransactionId("REN-123", "TENANT", 3L);

        assertEquals("REN-123", response.getTransactionId());
    }

    @Test
    void shouldReturnPaymentById() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment(1L, 3L, 7L, "SUCCESS")));

        var response = paymentService.getById(1L, "TENANT", 3L);

        assertEquals(1L, response.getId());
    }

    @Test
    void shouldDeleteOwnPayment() {
        Payment payment = payment(1L, 3L, 7L, "INITIATED");
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));

        paymentService.delete(1L, "TENANT", 3L);

        verify(paymentRepository).delete(payment);
    }

    @Test
    void shouldHandleRazorpayWebhook() throws Exception {
        String payload = "{}";
        Payment payment = payment(1L, 3L, 7L, "INITIATED");
        payment.setProviderReference("order_123");
        when(paymentGatewayService.verifyRazorpaySignature(payload, "sig")).thenReturn(true);
        when(objectMapper.readValue(eq(payload), eq(Map.class))).thenReturn(Map.of(
                "event", "payment.captured",
                "payload", Map.of("payment", Map.of("entity", Map.of("order_id", "order_123")))
        ));
        when(paymentRepository.findAll()).thenReturn(List.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = paymentService.handleRazorpayWebhook(payload, "sig");

        assertEquals("SUCCESS", response.getStatus());
    }

    @Test
    void shouldSendDuePaymentReminder() {
        Payment payment = payment(1L, 3L, 7L, "SUCCESS");
        payment.setPayerEmail("tenant@test.com");
        payment.setNextPaymentDueAt(LocalDateTime.now().minusDays(1));
        BookingInfoResponse booking = new BookingInfoResponse();
        booking.setStatus("CONFIRMED");

        when(paymentRepository.findByOwnerIdIsNull()).thenReturn(List.of());
        when(paymentRepository.findAll()).thenReturn(List.of(payment));
        when(bookingClient.getBooking(5L)).thenReturn(booking);

        paymentService.sendDuePaymentReminders();

        verify(notificationClient).sendNotification(any());
        verify(paymentRepository).save(payment);
    }

    @Test
    void shouldRejectCancelledBookingPayment() {
        PaymentRequest request = new PaymentRequest();
        request.setBookingId(5L);
        request.setPaymentMethod("CARD");
        BookingInfoResponse booking = new BookingInfoResponse();
        booking.setUserId(3L);
        booking.setStatus("CANCELLED");

        when(bookingClient.getBooking(5L)).thenReturn(booking);

        var exception = assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> paymentService.create(request, "TENANT", 3L, "tenant@test.com"));

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    private Payment payment(Long id, Long userId, Long ownerId, String status) {
        Payment payment = new Payment();
        payment.setId(id);
        payment.setUserId(userId);
        payment.setOwnerId(ownerId);
        payment.setBookingId(5L);
        payment.setPropertyId(9L);
        payment.setPropertyTitle("Sea View");
        payment.setAmount(BigDecimal.valueOf(25000));
        payment.setCurrency("INR");
        payment.setGatewayProvider("SIMULATION");
        payment.setPaymentMethod("CARD");
        payment.setStatus(status);
        payment.setTransactionId("REN-1");
        payment.setCreatedAt(LocalDateTime.now().minusDays(2));
        payment.setUpdatedAt(LocalDateTime.now().minusDays(1));
        return payment;
    }
}
