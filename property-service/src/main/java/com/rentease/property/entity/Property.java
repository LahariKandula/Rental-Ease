package com.rentease.property.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "properties")
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String location;
    private BigDecimal price;
    @Lob
    private String imageUrl;
    private Long ownerId;
    private boolean booked;
    private Long currentBookingId;
    private Long bookedByUserId;

    public Property() {
    }

    public Property(Long id, String title, String location, BigDecimal price, Long ownerId,
                    boolean booked, Long currentBookingId, Long bookedByUserId) {
        this(id, title, location, price, null, ownerId, booked, currentBookingId, bookedByUserId);
    }

    public Property(Long id, String title, String location, BigDecimal price, String imageUrl, Long ownerId,
                    boolean booked, Long currentBookingId, Long bookedByUserId) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.price = price;
        this.imageUrl = imageUrl;
        this.ownerId = ownerId;
        this.booked = booked;
        this.currentBookingId = currentBookingId;
        this.bookedByUserId = bookedByUserId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }

    public Long getCurrentBookingId() {
        return currentBookingId;
    }

    public void setCurrentBookingId(Long currentBookingId) {
        this.currentBookingId = currentBookingId;
    }

    public Long getBookedByUserId() {
        return bookedByUserId;
    }

    public void setBookedByUserId(Long bookedByUserId) {
        this.bookedByUserId = bookedByUserId;
    }
}
