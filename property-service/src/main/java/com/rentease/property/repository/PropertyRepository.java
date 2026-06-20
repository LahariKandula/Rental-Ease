package com.rentease.property.repository;

import com.rentease.property.entity.Property;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByOwnerId(Long ownerId);
    Property findFirstByTitleIgnoreCase(String title);
}
