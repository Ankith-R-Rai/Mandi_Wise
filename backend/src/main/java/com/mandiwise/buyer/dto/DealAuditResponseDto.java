package com.mandiwise.buyer.dto;

import java.math.BigDecimal;

public class DealAuditResponseDto {

    private String buyerName;
    private String buyerType;
    private String verificationStatus;
    private String commodityName;
    private double quantityKg;

    // Distances
    private double distanceToMandiKm;
    private double distanceToBuyerKm;
    private double fuelSavingsDistanceKm;

    // Option A: Mandi Auction Path
    private BigDecimal mandiModalPricePerKg;
    private BigDecimal mandiGrossRevenue;
    private BigDecimal mandiTransportCost;
    private BigDecimal mandiApmcCessAndCommission;
    private BigDecimal mandiNetEarnings;

    // Option B: Direct Buyer Deal Path
    private BigDecimal directAgreedPricePerKg;
    private BigDecimal directGrossRevenue;
    private BigDecimal directTransportCost;
    private BigDecimal directCommission; // Zero!
    private BigDecimal directNetEarnings;

    // Net Farmer Advantage
    private BigDecimal netFarmerAdvantage;
    private boolean isDirectDealBetter;
    private BigDecimal grossRevenueDifference;
    private BigDecimal transportCostSavings;
    private BigDecimal commissionSavings;
    private String auditSummary;

    public DealAuditResponseDto() {}

    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public String getBuyerType() {
        return buyerType;
    }

    public void setBuyerType(String buyerType) {
        this.buyerType = buyerType;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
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

    public double getDistanceToMandiKm() {
        return distanceToMandiKm;
    }

    public void setDistanceToMandiKm(double distanceToMandiKm) {
        this.distanceToMandiKm = distanceToMandiKm;
    }

    public double getDistanceToBuyerKm() {
        return distanceToBuyerKm;
    }

    public void setDistanceToBuyerKm(double distanceToBuyerKm) {
        this.distanceToBuyerKm = distanceToBuyerKm;
    }

    public double getFuelSavingsDistanceKm() {
        return fuelSavingsDistanceKm;
    }

    public void setFuelSavingsDistanceKm(double fuelSavingsDistanceKm) {
        this.fuelSavingsDistanceKm = fuelSavingsDistanceKm;
    }

    public BigDecimal getMandiModalPricePerKg() {
        return mandiModalPricePerKg;
    }

    public void setMandiModalPricePerKg(BigDecimal mandiModalPricePerKg) {
        this.mandiModalPricePerKg = mandiModalPricePerKg;
    }

    public BigDecimal getMandiGrossRevenue() {
        return mandiGrossRevenue;
    }

    public void setMandiGrossRevenue(BigDecimal mandiGrossRevenue) {
        this.mandiGrossRevenue = mandiGrossRevenue;
    }

    public BigDecimal getMandiTransportCost() {
        return mandiTransportCost;
    }

    public void setMandiTransportCost(BigDecimal mandiTransportCost) {
        this.mandiTransportCost = mandiTransportCost;
    }

    public BigDecimal getMandiApmcCessAndCommission() {
        return mandiApmcCessAndCommission;
    }

    public void setMandiApmcCessAndCommission(BigDecimal mandiApmcCessAndCommission) {
        this.mandiApmcCessAndCommission = mandiApmcCessAndCommission;
    }

    public BigDecimal getMandiNetEarnings() {
        return mandiNetEarnings;
    }

    public void setMandiNetEarnings(BigDecimal mandiNetEarnings) {
        this.mandiNetEarnings = mandiNetEarnings;
    }

    public BigDecimal getDirectAgreedPricePerKg() {
        return directAgreedPricePerKg;
    }

    public void setDirectAgreedPricePerKg(BigDecimal directAgreedPricePerKg) {
        this.directAgreedPricePerKg = directAgreedPricePerKg;
    }

    public BigDecimal getDirectGrossRevenue() {
        return directGrossRevenue;
    }

    public void setDirectGrossRevenue(BigDecimal directGrossRevenue) {
        this.directGrossRevenue = directGrossRevenue;
    }

    public BigDecimal getDirectTransportCost() {
        return directTransportCost;
    }

    public void setDirectTransportCost(BigDecimal directTransportCost) {
        this.directTransportCost = directTransportCost;
    }

    public BigDecimal getDirectCommission() {
        return directCommission;
    }

    public void setDirectCommission(BigDecimal directCommission) {
        this.directCommission = directCommission;
    }

    public BigDecimal getDirectNetEarnings() {
        return directNetEarnings;
    }

    public void setDirectNetEarnings(BigDecimal directNetEarnings) {
        this.directNetEarnings = directNetEarnings;
    }

    public BigDecimal getNetFarmerAdvantage() {
        return netFarmerAdvantage;
    }

    public void setNetFarmerAdvantage(BigDecimal netFarmerAdvantage) {
        this.netFarmerAdvantage = netFarmerAdvantage;
    }

    public boolean isDirectDealBetter() {
        return isDirectDealBetter;
    }

    public void setDirectDealBetter(boolean directDealBetter) {
        isDirectDealBetter = directDealBetter;
    }

    public BigDecimal getGrossRevenueDifference() {
        return grossRevenueDifference;
    }

    public void setGrossRevenueDifference(BigDecimal grossRevenueDifference) {
        this.grossRevenueDifference = grossRevenueDifference;
    }

    public BigDecimal getTransportCostSavings() {
        return transportCostSavings;
    }

    public void setTransportCostSavings(BigDecimal transportCostSavings) {
        this.transportCostSavings = transportCostSavings;
    }

    public BigDecimal getCommissionSavings() {
        return commissionSavings;
    }

    public void setCommissionSavings(BigDecimal commissionSavings) {
        this.commissionSavings = commissionSavings;
    }

    public String getAuditSummary() {
        return auditSummary;
    }

    public void setAuditSummary(String auditSummary) {
        this.auditSummary = auditSummary;
    }
}
