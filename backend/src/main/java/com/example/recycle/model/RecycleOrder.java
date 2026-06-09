package com.example.recycle.model;

import java.time.LocalDateTime;

public class RecycleOrder {
    private Long id;
    private Long phoneId;
    private String sellerName;
    private String contact;
    private String address;
    private Double latitude;
    private Double longitude;
    private int estimatedPrice;
    private String status;
    private LocalDateTime createdAt;

    public RecycleOrder() {
    }

    public RecycleOrder(Long id, Long phoneId, String sellerName, String contact, String address,
                        Double latitude, Double longitude, int estimatedPrice, String status, LocalDateTime createdAt) {
        this.id = id;
        this.phoneId = phoneId;
        this.sellerName = sellerName;
        this.contact = contact;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.estimatedPrice = estimatedPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPhoneId() {
        return phoneId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getContact() {
        return contact;
    }

    public String getAddress() {
        return address;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public int getEstimatedPrice() {
        return estimatedPrice;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
