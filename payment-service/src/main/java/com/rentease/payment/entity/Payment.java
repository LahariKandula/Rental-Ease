package com.rentease.payment.entity;

import jakarta.persistence.Entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long ownerId;
    private String payerEmail;
    private Long bookingId;
    private Long propertyId;
    private String propertyTitle;
    private BigDecimal amount;
    private String currency;
    private String gatewayProvider;
    private String paymentMethod;
    private String status;
    private String transactionId;
    private String providerReference;
    private String checkoutUrl;
    private String clientSecret;
    private LocalDateTime nextPaymentDueAt;
    private boolean dueReminderSent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Payment() {
    }

    public Payment(Long id, Long userId, Long ownerId, Long bookingId, Long propertyId, String propertyTitle,
                   BigDecimal amount, String currency, String gatewayProvider,
                   String paymentMethod, String status, String transactionId, String providerReference,
                   String checkoutUrl, String clientSecret,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, userId, ownerId, bookingId, propertyId, propertyTitle, amount, currency, gatewayProvider,
                paymentMethod, status, transactionId, providerReference, checkoutUrl, clientSecret,
                null, false, createdAt, updatedAt);
    }

    public Payment(Long id, Long userId, Long ownerId, Long bookingId, Long propertyId, String propertyTitle,
                   BigDecimal amount, String currency, String gatewayProvider,
                   String paymentMethod, String status, String transactionId, String providerReference,
                   String checkoutUrl, String clientSecret, LocalDateTime nextPaymentDueAt, boolean dueReminderSent,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.ownerId = ownerId;
        this.bookingId = bookingId;
        this.propertyId = propertyId;
        this.propertyTitle = propertyTitle;
        this.amount = amount;
        this.currency = currency;
        this.gatewayProvider = gatewayProvider;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.transactionId = transactionId;
        this.providerReference = providerReference;
        this.checkoutUrl = checkoutUrl;
        this.clientSecret = clientSecret;
        this.nextPaymentDueAt = nextPaymentDueAt;
        this.dueReminderSent = dueReminderSent;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getPayerEmail() {
        return payerEmail;
    }

    public void setPayerEmail(String payerEmail) {
        this.payerEmail = payerEmail;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public String getPropertyTitle() {
        return propertyTitle;
    }

    public void setPropertyTitle(String propertyTitle) {
        this.propertyTitle = propertyTitle;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getGatewayProvider() {
        return gatewayProvider;
    }

    public void setGatewayProvider(String gatewayProvider) {
        this.gatewayProvider = gatewayProvider;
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

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getProviderReference() {
        return providerReference;
    }

    public void setProviderReference(String providerReference) {
        this.providerReference = providerReference;
    }

    public String getCheckoutUrl() {
        return checkoutUrl;
    }

    public void setCheckoutUrl(String checkoutUrl) {
        this.checkoutUrl = checkoutUrl;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public LocalDateTime getNextPaymentDueAt() {
        return nextPaymentDueAt;
    }

    public void setNextPaymentDueAt(LocalDateTime nextPaymentDueAt) {
        this.nextPaymentDueAt = nextPaymentDueAt;
    }

    public boolean isDueReminderSent() {
        return dueReminderSent;
    }

    public void setDueReminderSent(boolean dueReminderSent) {
        this.dueReminderSent = dueReminderSent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
