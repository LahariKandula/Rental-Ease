package com.rentease.user.controller;

import com.rentease.user.dto.UserRequest;
import com.rentease.user.dto.UserResponse;
import com.rentease.user.dto.UserSelfUpdateRequest;
import com.rentease.user.dto.UserSyncRequest;
import com.rentease.user.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest request,
                                               @RequestHeader("X-Auth-Role") String role) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request, role));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll(@RequestHeader("X-Auth-Role") String role) {
        return ResponseEntity.ok(userService.getAll(role));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id,
                                                @RequestHeader("X-Auth-Role") String role) {
        return ResponseEntity.ok(userService.getById(id, role));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(@RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.ok(userService.getByEmail(email));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody UserRequest request,
                                               @RequestHeader("X-Auth-Role") String role) {
        return ResponseEntity.ok(userService.update(id, request, role));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMyProfile(@Valid @RequestBody UserSelfUpdateRequest request,
                                                        @RequestHeader("X-Auth-User") String email) {
        return ResponseEntity.ok(userService.updateMyProfile(email, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestHeader("X-Auth-Role") String role) {
        userService.delete(id, role);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/internal/sync")
    public ResponseEntity<Void> sync(@RequestBody UserSyncRequest request) {
        userService.syncProfile(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/internal/{id}")
    public ResponseEntity<UserResponse> getInternalById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getInternalById(id));
    }
}
