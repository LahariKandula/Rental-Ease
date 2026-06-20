package com.rentease.payment.dto;

import jakarta.validation.constraints.NotBlank;

public class PaymentStatusUpdateRequest {

    @NotBlank
    private String providerReference;

    public PaymentStatusUpdateRequest() {
    }

    public String getProviderReference() {
        return providerReference;
    }

    public void setProviderReference(String providerReference) {
        this.providerReference = providerReference;
    }
}
