package com.rentease.payment.dto;

import java.math.BigDecimal;

public class PaymentRequest {

    private Long userId;

    private Long bookingId;

    private BigDecimal amount;

    private String currency;

    private String paymentMethod;

    private String status;

    public PaymentRequest() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(Object amount) {
        if (amount == null || String.valueOf(amount).isBlank()) {
            this.amount = null;
            return;
        }
        try {
            this.amount = new BigDecimal(String.valueOf(amount).trim());
        } catch (NumberFormatException ignored) {
            this.amount = null;
        }
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
