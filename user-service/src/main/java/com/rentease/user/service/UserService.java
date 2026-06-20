package com.rentease.user.service;

import com.rentease.user.dto.UserRequest;
import com.rentease.user.dto.UserResponse;
import com.rentease.user.dto.UserSelfUpdateRequest;
import com.rentease.user.dto.UserSyncRequest;
import com.rentease.user.entity.UserProfile;
import com.rentease.user.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserResponse create(UserRequest request, String role) {
        requireAdmin(role);
        validateUniqueEmail(request.getEmail());

        UserProfile user = new UserProfile();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole().toUpperCase());
        return mapToResponse(userRepository.save(user));
    }

    public List<UserResponse> getAll(String role) {
        requireAdmin(role);
        List<UserResponse> responses = new ArrayList<>();
        for (UserProfile user : userRepository.findAll()) {
            responses.add(mapToResponse(user));
        }
        return responses;
    }

    public UserResponse getById(Long id, String role) {
        requireAdmin(role);
        return mapToResponse(findUser(id));
    }

    public UserResponse getByEmail(String email) {
        return mapToResponse(findUserByEmail(email));
    }

    public UserResponse getInternalById(Long id) {
        return mapToResponse(findUser(id));
    }

    public UserResponse update(Long id, UserRequest request, String role) {
        requireAdmin(role);
        UserProfile user = findUser(id);
        ensureEmailAvailableForUpdate(request.getEmail(), user.getId());
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole().toUpperCase());
        return mapToResponse(userRepository.save(user));
    }

    public UserResponse updateMyProfile(String email, UserSelfUpdateRequest request) {
        UserProfile user = findUserByEmail(email);
        user.setName(request.getName());
        return mapToResponse(userRepository.save(user));
    }

    public void delete(Long id, String role) {
        requireAdmin(role);
        userRepository.delete(findUser(id));
    }

    public void syncProfile(UserSyncRequest request) {
        UserProfile user = userRepository.findByEmail(request.getEmail()).orElseGet(UserProfile::new);
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole().toUpperCase());
        userRepository.save(user);
    }

    private UserProfile findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private UserProfile findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found"));
    }

    private void validateUniqueEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
        }
    }

    private void ensureEmailAvailableForUpdate(String email, Long currentUserId) {
        userRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentUserId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
            }
        });
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }

    private UserResponse mapToResponse(UserProfile user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        return response;
    }
}
