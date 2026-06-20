package com.rentease.gateway.config;

import java.util.List;
import java.util.function.Predicate;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class RouteValidator {

    private static final List<String> OPEN_API_ENDPOINTS = List.of("/auth");

    public final Predicate<ServerHttpRequest> isSecured =
            request -> OPEN_API_ENDPOINTS.stream().noneMatch(uri -> request.getURI().getPath().startsWith(uri));
}
