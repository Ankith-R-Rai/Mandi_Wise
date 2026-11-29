package com.mandiwise.buyer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "buyers")
public class Buyer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(name = "buyer_type", nullable = false, length = 60)
    private String buyerType;

    @Column(name = "contact_person", length = 150)
    private String contactPerson;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(length = 255)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(nullable = false, length = 100)
    private String state = "Karnataka";

    @Column(name = "highway_corridor", length = 50)
    private String highwayCorridor;

    @Column(name = "waypoint_landmark", length = 150)
    private String waypointLandmark;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "verification_status", nullable = false, length = 30)
    private String verificationStatus = "UNVERIFIED";

    @Column(name = "verification_badge_reason", columnDefinition = "TEXT")
    private String verificationBadgeReason;

    @Column(name = "operating_hours", length = 100)
    private String operatingHours = "06:00 AM - 09:00 PM";

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @OneToMany(mappedBy = "buyer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BuyerCommodity> buyerCommodities = new ArrayList<>();

    public Buyer() {}

    public Buyer(String name, String buyerType, String contactPerson, String phoneNumber,
                 String email, String address, String district, String state,
                 String highwayCorridor, String waypointLandmark,
                 BigDecimal latitude, BigDecimal longitude,
                 String verificationStatus, String verificationBadgeReason) {
        this.name = name;
        this.buyerType = buyerType;
        this.contactPerson = contactPerson;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.district = district;
        this.state = state != null ? state : "Karnataka";
        this.highwayCorridor = highwayCorridor;
        this.waypointLandmark = waypointLandmark;
        this.latitude = latitude;
        this.longitude = longitude;
        this.verificationStatus = verificationStatus != null ? verificationStatus : "UNVERIFIED";
        this.verificationBadgeReason = verificationBadgeReason;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBuyerType() {
        return buyerType;
    }

    public void setBuyerType(String buyerType) {
        this.buyerType = buyerType;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getHighwayCorridor() {
        return highwayCorridor;
    }

    public void setHighwayCorridor(String highwayCorridor) {
        this.highwayCorridor = highwayCorridor;
    }

    public String getWaypointLandmark() {
        return waypointLandmark;
    }

    public void setWaypointLandmark(String waypointLandmark) {
        this.waypointLandmark = waypointLandmark;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public String getVerificationBadgeReason() {
        return verificationBadgeReason;
    }

    public void setVerificationBadgeReason(String verificationBadgeReason) {
        this.verificationBadgeReason = verificationBadgeReason;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<BuyerCommodity> getBuyerCommodities() {
        return buyerCommodities;
    }

    public void setBuyerCommodities(List<BuyerCommodity> buyerCommodities) {
        this.buyerCommodities = buyerCommodities;
    }

    public void addBuyerCommodity(BuyerCommodity bc) {
        this.buyerCommodities.add(bc);
        bc.setBuyer(this);
    }
}
