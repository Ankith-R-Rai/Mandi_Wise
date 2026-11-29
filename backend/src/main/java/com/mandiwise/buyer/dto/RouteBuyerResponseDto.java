package com.mandiwise.buyer.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RouteBuyerResponseDto {

    private String originDistrict;
    private String destinationDistrict;
    private String highwayCorridor;
    private double totalRouteDistanceKm;
    private List<String> corridorWaypoints = new ArrayList<>();
    private List<BuyerDto> originBuyers = new ArrayList<>();
    private List<BuyerDto> enRouteBuyers = new ArrayList<>();
    private List<BuyerDto> destinationBuyers = new ArrayList<>();
    private int totalBuyersFound;
    private BigDecimal mandiModalPricePerKg;
    private BigDecimal estimatedMandiNetEarnings;

    public RouteBuyerResponseDto() {}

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

    public String getHighwayCorridor() {
        return highwayCorridor;
    }

    public void setHighwayCorridor(String highwayCorridor) {
        this.highwayCorridor = highwayCorridor;
    }

    public double getTotalRouteDistanceKm() {
        return totalRouteDistanceKm;
    }

    public void setTotalRouteDistanceKm(double totalRouteDistanceKm) {
        this.totalRouteDistanceKm = totalRouteDistanceKm;
    }

    public List<String> getCorridorWaypoints() {
        return corridorWaypoints;
    }

    public void setCorridorWaypoints(List<String> corridorWaypoints) {
        this.corridorWaypoints = corridorWaypoints;
    }

    public List<BuyerDto> getOriginBuyers() {
        return originBuyers;
    }

    public void setOriginBuyers(List<BuyerDto> originBuyers) {
        this.originBuyers = originBuyers;
    }

    public List<BuyerDto> getEnRouteBuyers() {
        return enRouteBuyers;
    }

    public void setEnRouteBuyers(List<BuyerDto> enRouteBuyers) {
        this.enRouteBuyers = enRouteBuyers;
    }

    public List<BuyerDto> getDestinationBuyers() {
        return destinationBuyers;
    }

    public void setDestinationBuyers(List<BuyerDto> destinationBuyers) {
        this.destinationBuyers = destinationBuyers;
    }

    public int getTotalBuyersFound() {
        return totalBuyersFound;
    }

    public void setTotalBuyersFound(int totalBuyersFound) {
        this.totalBuyersFound = totalBuyersFound;
    }

    public BigDecimal getMandiModalPricePerKg() {
        return mandiModalPricePerKg;
    }

    public void setMandiModalPricePerKg(BigDecimal mandiModalPricePerKg) {
        this.mandiModalPricePerKg = mandiModalPricePerKg;
    }

    public BigDecimal getEstimatedMandiNetEarnings() {
        return estimatedMandiNetEarnings;
    }

    public void setEstimatedMandiNetEarnings(BigDecimal estimatedMandiNetEarnings) {
        this.estimatedMandiNetEarnings = estimatedMandiNetEarnings;
    }
}
