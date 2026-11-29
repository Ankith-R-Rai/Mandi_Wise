package com.mandiwise.buyer.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class DealAuditRequestDto {

    private UUID buyerId;
    private String commodityName;
    private double quantityKg = 1000.0;
    private Double buyerVolumeKg; // Partial volume sold to buyer (e.g. 150-250 kg)
    private String originDistrict;
    private String destinationDistrict;
    private BigDecimal negotiatedPricePerKg; // User slider value (null = buyer quoted price)
    private Double transportRatePerKm = 4.5; // Freight rate per km per ton

    public DealAuditRequestDto() {}

    public UUID getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(UUID buyerId) {
        this.buyerId = buyerId;
    }

    public String getCommodityName() {
        return commodityName;
    }

    public void setCommodityName(String commodityName) {
        this.commodityName = commodityName;
    }

    public double getQuantityKg() {
        return quantityKg;
    }

    public void setQuantityKg(double quantityKg) {
        this.quantityKg = quantityKg;
    }

    public Double getBuyerVolumeKg() {
        return buyerVolumeKg;
    }

    public void setBuyerVolumeKg(Double buyerVolumeKg) {
        this.buyerVolumeKg = buyerVolumeKg;
    }

    public String getOriginDistrict() {
        return originDistrict;
    }

    public void setOriginDistrict(String originDistrict) {
        this.originDistrict = originDistrict;
    }

    public String getDestinationDistrict() {
        return destinationDistrict;
    }

    public void setDestinationDistrict(String destinationDistrict) {
        this.destinationDistrict = destinationDistrict;
    }

    public BigDecimal getNegotiatedPricePerKg() {
        return negotiatedPricePerKg;
    }

    public void setNegotiatedPricePerKg(BigDecimal negotiatedPricePerKg) {
        this.negotiatedPricePerKg = negotiatedPricePerKg;
    }

    public Double getTransportRatePerKm() {
        return transportRatePerKm;
    }

    public void setTransportRatePerKm(Double transportRatePerKm) {
        this.transportRatePerKm = transportRatePerKm;
    }
}
