package com.rentease.apigateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RouteValidatorTest {

    @Test
    void shouldTreatAuthEndpointAsOpen() {
        RouteValidator validator = new RouteValidator();

        boolean secured = validator.isSecured.test(MockServerHttpRequest.get("/auth/login").build());

        assertFalse(secured);
    }

    @Test
    void shouldTreatWebhookEndpointsAsOpen() {
        RouteValidator validator = new RouteValidator();

        assertFalse(validator.isSecured.test(MockServerHttpRequest.post("/payments/webhooks/stripe").build()));
        assertFalse(validator.isSecured.test(MockServerHttpRequest.post("/payments/webhooks/razorpay").build()));
    }

    @Test
    void shouldTreatBusinessEndpointsAsSecured() {
        RouteValidator validator = new RouteValidator();

        boolean secured = validator.isSecured.test(MockServerHttpRequest.get("/users").build());

        assertTrue(secured);
    }
}
