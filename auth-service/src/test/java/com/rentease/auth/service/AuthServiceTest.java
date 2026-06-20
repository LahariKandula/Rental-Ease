package com.rentease.auth.service;

import com.rentease.auth.client.NotificationClient;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.RegisterRequest;
import com.rentease.auth.dto.UserProfileSyncRequest;
import com.rentease.auth.entity.AuthUser;
import com.rentease.auth.repository.AuthUserRepository;
import com.rentease.auth.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthUserRepository authUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "maxSyncAttempts", 1);
        ReflectionTestUtils.setField(authService, "syncRetryDelayMs", 0L);
    }

    @Test
    void shouldRegisterAndSyncProfile() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Tenant User");
        request.setEmail("tenant@rentease.com");
        request.setPassword("secret");
        request.setRole("tenant");
        AuthUser savedUser = new AuthUser(10L, "Tenant User", "tenant@rentease.com", "encoded", "TENANT");

        when(authUserRepository.existsByEmail("tenant@rentease.com")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("encoded");
        when(authUserRepository.save(any(AuthUser.class))).thenReturn(savedUser);
        var response = authService.register(request);

        assertEquals(10L, response.getUserId());
        assertNull(response.getToken());

        ArgumentCaptor<UserProfileSyncRequest> captor = ArgumentCaptor.forClass(UserProfileSyncRequest.class);
        verify(restTemplate).postForObject(eq("http://USER-SERVICE/users/internal/sync"), captor.capture(), eq(Void.class));
        assertEquals("tenant@rentease.com", captor.getValue().getEmail());
    }

    @Test
    void shouldRollbackWhenSyncFails() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Tenant User");
        request.setEmail("tenant@rentease.com");
        request.setPassword("secret");
        request.setRole("TENANT");
        AuthUser savedUser = new AuthUser(10L, "Tenant User", "tenant@rentease.com", "encoded", "TENANT");

        when(authUserRepository.existsByEmail("tenant@rentease.com")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("encoded");
        when(authUserRepository.save(any(AuthUser.class))).thenReturn(savedUser);
        when(restTemplate.postForObject(eq("http://USER-SERVICE/users/internal/sync"), any(), eq(Void.class)))
                .thenThrow(new RuntimeException("down"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.register(request));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
        verify(authUserRepository).delete(savedUser);
    }

    @Test
    void shouldRejectAdminSignup() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Second Admin");
        request.setEmail("second-admin@rentease.com");
        request.setPassword("secret");
        request.setRole("ADMIN");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.register(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("You cannot create an admin account from signup. Please use an existing admin account.",
                exception.getReason());
    }

    @Test
    void shouldLoginUser() {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@rentease.com");
        request.setPassword("secret");
        AuthUser existing = new AuthUser(1L, "Admin", "admin@rentease.com", "encoded", "ADMIN");

        when(authUserRepository.findByEmail("admin@rentease.com")).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("secret", "encoded")).thenReturn(true);
        when(jwtService.generateToken(existing)).thenReturn("admin-token");

        var response = authService.login(request);

        assertEquals(1L, response.getUserId());
        assertEquals("admin-token", response.getToken());
        assertEquals("ADMIN", response.getRole());
    }
}
