package com.rentease.booking.repository;

import com.rentease.booking.entity.Booking;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByOwnerId(Long ownerId);
    List<Booking> findByPropertyId(Long propertyId);
    List<Booking> findByStatus(String status);
    boolean existsByPropertyIdAndDateAndStatusIn(Long propertyId, LocalDate date, List<String> statuses);
}
