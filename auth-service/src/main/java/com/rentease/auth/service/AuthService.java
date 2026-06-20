package com.rentease.auth.service;

import com.rentease.auth.client.NotificationClient;
import com.rentease.auth.dto.AuthResponse;
import com.rentease.auth.dto.ForgotPasswordRequest;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.NotificationRequest;
import com.rentease.auth.dto.RegisterRequest;
import com.rentease.auth.dto.ResetPasswordRequest;
import com.rentease.auth.dto.UserProfileSyncRequest;
import com.rentease.auth.dto.VerifyResetCodeRequest;
import com.rentease.auth.entity.AuthUser;
import com.rentease.auth.repository.AuthUserRepository;
import com.rentease.auth.security.JwtService;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private static final SecureRandom RESET_CODE_RANDOM = new SecureRandom();

    @Autowired
    private AuthUserRepository authUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private NotificationClient notificationClient;

    @Value("${user.profile.sync.max-attempts:5}")
    private int maxSyncAttempts;

    @Value("${user.profile.sync.retry-delay-ms:1000}")
    private long syncRetryDelayMs;

    public AuthResponse register(RegisterRequest request) {
        if ("ADMIN".equalsIgnoreCase(request.getRole())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You cannot create an admin account from signup. Please use an existing admin account.");
        }
        if (authUserRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already registered");
        }

        AuthUser user = new AuthUser();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole().toUpperCase());

        AuthUser savedUser = authUserRepository.save(user);

        try {
            syncUserProfile(savedUser);
        } catch (ResponseStatusException ex) {
            authUserRepository.delete(savedUser);
            throw ex;
        }

        sendRegistrationNotification(savedUser);

        AuthResponse response = new AuthResponse();
        response.setUserId(savedUser.getId());
        response.setToken(null);
        response.setEmail(savedUser.getEmail());
        response.setRole(savedUser.getRole());
        response.setMessage("User registered successfully. Please login to get your token");
        return response;
    }

    public AuthResponse login(LoginRequest request) {
        AuthUser user = authUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is not registered"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong password");
        }

        sendLoginNotification(user);

        AuthResponse response = new AuthResponse();
        response.setUserId(user.getId());
        response.setToken(jwtService.generateToken(user));
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setMessage("Login successful");
        return response;
    }

    public AuthResponse requestPasswordReset(ForgotPasswordRequest request) {
        AuthUser user = authUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email is not registered"));

        String code = String.format("%06d", RESET_CODE_RANDOM.nextInt(1_000_000));
        user.setPasswordResetCode(passwordEncoder.encode(code));
        user.setPasswordResetExpiresAt(LocalDateTime.now().plusMinutes(10));
        AuthUser savedUser = authUserRepository.save(user);

        sendPasswordResetNotification(savedUser, code);
        return messageResponse(savedUser, "Password reset code sent to your email");
    }

    public AuthResponse verifyResetCode(VerifyResetCodeRequest request) {
        AuthUser user = findUserForValidResetCode(request.getEmail(), request.getCode());
        return messageResponse(user, "Code verified. You can reset your password now.");
    }

    public AuthResponse resetPassword(ResetPasswordRequest request) {
        AuthUser user = findUserForValidResetCode(request.getEmail(), request.getCode());
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetCode(null);
        user.setPasswordResetExpiresAt(null);
        AuthUser savedUser = authUserRepository.save(user);
        sendPasswordChangedNotification(savedUser);
        return messageResponse(savedUser, "Password reset successful. Please login with your new password.");
    }

    private void syncUserProfile(AuthUser savedUser) {
        UserProfileSyncRequest request = new UserProfileSyncRequest();
        request.setName(savedUser.getName());
        request.setEmail(savedUser.getEmail());
        request.setRole(savedUser.getRole());

        for (int attempt = 1; attempt <= maxSyncAttempts; attempt++) {
            try {
                restTemplate.postForObject("http://USER-SERVICE/users/internal/sync", request, Void.class);
                return;
            } catch (Exception ex) {
                if (attempt == maxSyncAttempts) {
                    throw new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "Registration failed because user profile could not be created in user-service");
                }
                sleepBeforeRetry();
            }
        }
    }

    private void sleepBeforeRetry() {
        try {
            Thread.sleep(syncRetryDelayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Profile sync retry interrupted");
        }
    }

    private void sendRegistrationNotification(AuthUser user) {
        NotificationRequest request = new NotificationRequest();
        request.setType("SIGNUP_WELCOME");
        request.setRecipient(user.getEmail());
        request.setMessage("Welcome to RentEase, " + user.getName()
                + ". Your " + user.getRole() + " account is ready. You can now sign in and start using the platform.");
        notificationClient.sendNotification(request);
    }

    private void sendLoginNotification(AuthUser user) {
        NotificationRequest request = new NotificationRequest();
        request.setType("LOGIN_ALERT");
        request.setRecipient(user.getEmail());
        request.setMessage("Hi " + user.getName()
                + ", your RentEase account was just signed in. If this was not you, reset your password immediately.");
        notificationClient.sendNotification(request);
    }

    private void sendPasswordResetNotification(AuthUser user, String code) {
        NotificationRequest request = new NotificationRequest();
        request.setType("PASSWORD_RESET_CODE");
        request.setRecipient(user.getEmail());
        request.setMessage("Hi " + user.getName() + ", your RentEase password reset code is " + code
                + ". This code expires in 10 minutes.");
        notificationClient.sendNotification(request);
    }

    private void sendPasswordChangedNotification(AuthUser user) {
        NotificationRequest request = new NotificationRequest();
        request.setType("PASSWORD_CHANGED");
        request.setRecipient(user.getEmail());
        request.setMessage("Hi " + user.getName()
                + ", your RentEase password was changed successfully. You can now login with the new password.");
        notificationClient.sendNotification(request);
    }

    private AuthUser findUserForValidResetCode(String email, String code) {
        AuthUser user = authUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email is not registered"));

        if (user.getPasswordResetCode() == null || !passwordEncoder.matches(code, user.getPasswordResetCode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The reset code is incorrect");
        }
        if (user.getPasswordResetExpiresAt() == null || user.getPasswordResetExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The reset code has expired");
        }
        return user;
    }

    private AuthResponse messageResponse(AuthUser user, String message) {
        AuthResponse response = new AuthResponse();
        response.setUserId(user.getId());
        response.setToken(null);
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setMessage(message);
        return response;
    }
}
