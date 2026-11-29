package com.mandiwise.buyer.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BuyerDto {

    private UUID id;
    private String name;
    private String buyerType;
    private String contactPerson;
    private String phoneNumber;
    private String email;
    private String address;
    private String district;
    private String state;
    private String highwayCorridor;
    private String waypointLandmark;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String verificationStatus;
    private String verificationBadgeReason;
    private String operatingHours;
    private List<BuyerCommodityDto> commodities = new ArrayList<>();
    private String stage; // ORIGIN, EN_ROUTE, DESTINATION
    private Double distanceFromOriginKm;

    public BuyerDto() {}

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

    public List<BuyerCommodityDto> getCommodities() {
        return commodities;
    }

    public void setCommodities(List<BuyerCommodityDto> commodities) {
        this.commodities = commodities;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Double getDistanceFromOriginKm() {
        return distanceFromOriginKm;
    }

    public void setDistanceFromOriginKm(Double distanceFromOriginKm) {
        this.distanceFromOriginKm = distanceFromOriginKm;
    }
}
