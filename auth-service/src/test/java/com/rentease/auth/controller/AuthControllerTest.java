package com.rentease.auth.controller;

import com.rentease.auth.dto.AuthResponse;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.RegisterRequest;
import com.rentease.auth.service.AuthService;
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
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void shouldRegisterUser() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("tenant@rentease.com");
        AuthResponse response = new AuthResponse();
        response.setEmail("tenant@rentease.com");

        when(authService.register(request)).thenReturn(response);

        var result = authController.register(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals("tenant@rentease.com", result.getBody().getEmail());
        verify(authService).register(request);
    }

    @Test
    void shouldLoginUser() {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@rentease.com");
        AuthResponse response = new AuthResponse();
        response.setToken("jwt-token");

        when(authService.login(request)).thenReturn(response);

        var result = authController.login(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("jwt-token", result.getBody().getToken());
        verify(authService).login(request);
    }
}
