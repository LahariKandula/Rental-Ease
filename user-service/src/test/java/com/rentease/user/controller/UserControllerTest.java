package com.rentease.user.controller;

import com.rentease.user.dto.UserRequest;
import com.rentease.user.dto.UserResponse;
import com.rentease.user.dto.UserSelfUpdateRequest;
import com.rentease.user.dto.UserSyncRequest;
import com.rentease.user.service.UserService;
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
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void shouldCreateUser() {
        UserRequest request = new UserRequest();
        UserResponse response = new UserResponse();
        response.setId(1L);

        when(userService.create(request, "ADMIN")).thenReturn(response);

        var result = userController.create(request, "ADMIN");

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(1L, result.getBody().getId());
    }

    @Test
    void shouldReturnMyProfile() {
        UserResponse response = new UserResponse();
        response.setEmail("tenant@rentease.com");

        when(userService.getByEmail("tenant@rentease.com")).thenReturn(response);

        var result = userController.getMyProfile("tenant@rentease.com");

        assertEquals("tenant@rentease.com", result.getBody().getEmail());
    }

    @Test
    void shouldSyncProfile() {
        UserSyncRequest request = new UserSyncRequest();

        var result = userController.sync(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(userService).syncProfile(request);
    }

    @Test
    void shouldReturnAllUsers() {
        when(userService.getAll("ADMIN")).thenReturn(List.of(new UserResponse()));

        var result = userController.getAll("ADMIN");

        assertEquals(1, result.getBody().size());
    }

    @Test
    void shouldUpdateMyProfile() {
        UserSelfUpdateRequest request = new UserSelfUpdateRequest();
        UserResponse response = new UserResponse();
        response.setName("Updated");

        when(userService.updateMyProfile("mail@test.com", request)).thenReturn(response);

        var result = userController.updateMyProfile(request, "mail@test.com");

        assertEquals("Updated", result.getBody().getName());
    }
}
