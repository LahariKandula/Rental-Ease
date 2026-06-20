package com.rentease.payment.controller;

import com.rentease.payment.dto.PaymentRequest;
import com.rentease.payment.dto.PaymentResponse;
import com.rentease.payment.dto.PaymentStatusUpdateRequest;
import com.rentease.payment.dto.RazorpayPaymentConfirmRequest;
import com.rentease.payment.service.PaymentService;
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
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    @Test
    void shouldCreatePayment() {
        PaymentRequest request = new PaymentRequest();
        PaymentResponse response = new PaymentResponse();
        response.setId(1L);

        when(paymentService.create(request, "TENANT", 3L, "tenant@test.com")).thenReturn(response);

        var result = paymentController.create(request, "TENANT", 3L, "tenant@test.com");

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(1L, result.getBody().getId());
    }

    @Test
    void shouldHandleWebhook() {
        PaymentResponse response = new PaymentResponse();
        response.setStatus("SUCCESS");

        when(paymentService.handleStripeWebhook("{}", "sig")).thenReturn(response);

        var result = paymentController.handleStripeWebhook("{}", "sig");

        assertEquals("SUCCESS", result.getBody().getStatus());
    }

    @Test
    void shouldMarkPaymentSuccess() {
        PaymentStatusUpdateRequest request = new PaymentStatusUpdateRequest();
        request.setProviderReference("ref");
        PaymentResponse response = new PaymentResponse();
        response.setStatus("SUCCESS");

        when(paymentService.updateStatus(1L, "SUCCESS", "ref", "ADMIN", "admin@test.com")).thenReturn(response);

        var result = paymentController.markSuccess(1L, request, "ADMIN", "admin@test.com");

        assertEquals("SUCCESS", result.getBody().getStatus());
    }

    @Test
    void shouldConfirmRazorpayPayment() {
        RazorpayPaymentConfirmRequest request = new RazorpayPaymentConfirmRequest();
        request.setRazorpayPaymentId("pay_1");
        request.setRazorpayOrderId("order_1");
        request.setRazorpaySignature("sig_1");
        PaymentResponse response = new PaymentResponse();
        response.setStatus("SUCCESS");

        when(paymentService.confirmRazorpayPayment(1L, request, "TENANT", 3L, "tenant@test.com"))
                .thenReturn(response);

        var result = paymentController.confirmRazorpayPayment(1L, request, "TENANT", 3L, "tenant@test.com");

        assertEquals("SUCCESS", result.getBody().getStatus());
    }

    @Test
    void shouldGetMyPayments() {
        when(paymentService.getMyPayments(3L)).thenReturn(List.of(new PaymentResponse()));

        var result = paymentController.getMyPayments(3L);

        assertEquals(1, result.getBody().size());
    }

    @Test
    void shouldDeletePayment() {
        var result = paymentController.delete(1L, "TENANT", 3L);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(paymentService).delete(1L, "TENANT", 3L);
    }
}
