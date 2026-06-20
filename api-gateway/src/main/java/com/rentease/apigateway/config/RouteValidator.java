package com.rentease.apigateway.config;

import java.util.List;
import java.util.function.Predicate;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class RouteValidator {

    private static final List<String> OPEN_API_ENDPOINTS = List.of(
            "/auth",
            "/payments/webhooks/stripe",
            "/payments/webhooks/razorpay"
    );

    public final Predicate<ServerHttpRequest> isSecured =
            request -> OPEN_API_ENDPOINTS.stream().noneMatch(uri -> request.getURI().getPath().startsWith(uri));
}
