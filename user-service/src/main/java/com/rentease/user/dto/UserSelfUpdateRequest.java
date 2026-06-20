package com.rentease.user.dto;

import jakarta.validation.constraints.NotBlank;

public class UserSelfUpdateRequest {

    @NotBlank
    private String name;

    public UserSelfUpdateRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
