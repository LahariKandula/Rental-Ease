package com.rentease.user.service;

import com.rentease.user.dto.UserRequest;
import com.rentease.user.dto.UserSelfUpdateRequest;
import com.rentease.user.dto.UserSyncRequest;
import com.rentease.user.entity.UserProfile;
import com.rentease.user.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldCreateUserForAdmin() {
        UserRequest request = new UserRequest();
        request.setName("Owner");
        request.setEmail("owner@test.com");
        request.setRole("owner");

        when(userRepository.existsByEmail("owner@test.com")).thenReturn(false);
        when(userRepository.save(any(UserProfile.class))).thenAnswer(invocation -> {
            UserProfile profile = invocation.getArgument(0);
            profile.setId(2L);
            return profile;
        });

        var response = userService.create(request, "ADMIN");

        assertEquals(2L, response.getId());
        assertEquals("OWNER", response.getRole());
    }

    @Test
    void shouldRejectListingForNonAdmin() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userService.getAll("TENANT"));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void shouldReturnAllUsersForAdmin() {
        when(userRepository.findAll()).thenReturn(List.of(
                new UserProfile(1L, "Admin", "admin@test.com", "ADMIN"),
                new UserProfile(2L, "Tenant", "tenant@test.com", "TENANT")
        ));

        var result = userService.getAll("ADMIN");

        assertEquals(2, result.size());
    }

    @Test
    void shouldUpdateOwnProfile() {
        UserProfile profile = new UserProfile(2L, "Old", "tenant@test.com", "TENANT");
        UserSelfUpdateRequest request = new UserSelfUpdateRequest();
        request.setName("New");

        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(profile));
        when(userRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = userService.updateMyProfile("tenant@test.com", request);

        assertEquals("New", response.getName());
    }

    @Test
    void shouldSyncExistingProfile() {
        UserProfile profile = new UserProfile(2L, "Old", "owner@test.com", "TENANT");
        UserSyncRequest request = new UserSyncRequest();
        request.setName("Owner");
        request.setEmail("owner@test.com");
        request.setRole("OWNER");

        when(userRepository.findByEmail("owner@test.com")).thenReturn(Optional.of(profile));

        userService.syncProfile(request);

        assertEquals("OWNER", profile.getRole());
        verify(userRepository).save(profile);
    }

    @Test
    void shouldReturnUserByIdForAdmin() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(
                new UserProfile(2L, "Tenant", "tenant@test.com", "TENANT")
        ));

        var response = userService.getById(2L, "ADMIN");

        assertEquals("tenant@test.com", response.getEmail());
    }

    @Test
    void shouldReturnUserByEmail() {
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(
                new UserProfile(2L, "Tenant", "tenant@test.com", "TENANT")
        ));

        var response = userService.getByEmail("tenant@test.com");

        assertEquals(2L, response.getId());
    }

    @Test
    void shouldReturnInternalUserById() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(
                new UserProfile(2L, "Tenant", "tenant@test.com", "TENANT")
        ));

        var response = userService.getInternalById(2L);

        assertEquals("TENANT", response.getRole());
    }

    @Test
    void shouldUpdateUserForAdmin() {
        UserRequest request = new UserRequest();
        request.setName("Updated");
        request.setEmail("updated@test.com");
        request.setRole("admin");
        UserProfile profile = new UserProfile(2L, "Old", "old@test.com", "TENANT");

        when(userRepository.findById(2L)).thenReturn(Optional.of(profile));
        when(userRepository.findByEmail("updated@test.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = userService.update(2L, request, "ADMIN");

        assertEquals("Updated", response.getName());
        assertEquals("ADMIN", response.getRole());
    }

    @Test
    void shouldRejectUpdateWhenEmailBelongsToAnotherUser() {
        UserRequest request = new UserRequest();
        request.setName("Updated");
        request.setEmail("used@test.com");
        request.setRole("TENANT");

        when(userRepository.findById(2L)).thenReturn(Optional.of(
                new UserProfile(2L, "Old", "old@test.com", "TENANT")
        ));
        when(userRepository.findByEmail("used@test.com")).thenReturn(Optional.of(
                new UserProfile(3L, "Other", "used@test.com", "OWNER")
        ));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userService.update(2L, request, "ADMIN"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void shouldDeleteUserForAdmin() {
        UserProfile profile = new UserProfile(2L, "Tenant", "tenant@test.com", "TENANT");
        when(userRepository.findById(2L)).thenReturn(Optional.of(profile));

        userService.delete(2L, "ADMIN");

        verify(userRepository).delete(profile);
    }

    @Test
    void shouldSyncNewProfile() {
        UserSyncRequest request = new UserSyncRequest();
        request.setName("New");
        request.setEmail("new@test.com");
        request.setRole("TENANT");
        when(userRepository.findByEmail("new@test.com")).thenReturn(Optional.empty());

        userService.syncProfile(request);

        verify(userRepository).save(any(UserProfile.class));
    }

    @Test
    void shouldReturnNotFoundWhenUserIsMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> userService.getById(99L, "ADMIN"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
