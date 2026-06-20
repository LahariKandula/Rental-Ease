package com.rentease.payment.repository;

import com.rentease.payment.entity.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUserId(Long userId);
    List<Payment> findByOwnerId(Long ownerId);
    List<Payment> findByBookingId(Long bookingId);
    List<Payment> findByOwnerIdIsNull();
    Payment findByTransactionId(String transactionId);
}
