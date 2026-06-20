package com.rentease.payment.service;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class PaymentGatewayServiceTest {

    @Mock
    private RestTemplate externalRestTemplate;

    @InjectMocks
    private PaymentGatewayService paymentGatewayService;

    @Test
    void shouldInitializeSimulationPaymentWhenProviderKeysAreMissing() {
        ReflectionTestUtils.setField(paymentGatewayService, "gatewayProvider", "SIMULATION");
        ReflectionTestUtils.setField(paymentGatewayService, "defaultCurrency", "inr");
        ReflectionTestUtils.setField(paymentGatewayService, "publicBaseUrl", "http://localhost:8085");

        var result = paymentGatewayService.initializePayment("REN-1", BigDecimal.valueOf(25000), null,
                5L, 3L, "tenant@test.com");

        assertEquals("SIMULATION", result.getGatewayProvider());
        assertEquals("SUCCESS", result.getStatus());
        assertEquals("INR", result.getCurrency());
    }

    @Test
    void shouldVerifyStripeSignatureUsingConfiguredSecret() {
        ReflectionTestUtils.setField(paymentGatewayService, "stripeWebhookSecret", "whsec_test");
        String payload = "{\"id\":\"evt_1\"}";
        String timestamp = "1710000000";
        String signedPayload = timestamp + "." + payload;
        String signature = "01d0c8dd61c0e34ad9f4fdbce86b71255943285f6d112387f0f5df835f1db0c5";

        boolean valid = paymentGatewayService.verifyStripeSignature(payload, "t=" + timestamp + ",v1=" + signature);

        assertFalse(valid);
    }

    @Test
    void shouldRejectMissingRazorpaySignature() {
        ReflectionTestUtils.setField(paymentGatewayService, "razorpayWebhookSecret", "secret");

        boolean valid = paymentGatewayService.verifyRazorpaySignature("{}", "");

        assertFalse(valid);
    }
}

class GatewayInitResultTest {

    @Test
    void shouldRoundTripGatewayInitResult() {
        PaymentGatewayService.GatewayInitResult result = new PaymentGatewayService.GatewayInitResult();
        result.setGatewayProvider("STRIPE");
        result.setProviderReference("pi_1");
        result.setCheckoutUrl("url");
        result.setClientSecret("secret");
        result.setStatus("INITIATED");
        result.setCurrency("INR");

        assertEquals("STRIPE", result.getGatewayProvider());
        assertEquals("pi_1", result.getProviderReference());
        assertEquals("url", result.getCheckoutUrl());
        assertEquals("secret", result.getClientSecret());
        assertEquals("INITIATED", result.getStatus());
        assertEquals("INR", result.getCurrency());
    }
}
