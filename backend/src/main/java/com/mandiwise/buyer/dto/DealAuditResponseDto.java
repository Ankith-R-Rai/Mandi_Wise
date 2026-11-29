package com.mandiwise.buyer.dto;

import java.math.BigDecimal;

public class DealAuditResponseDto {

    private String buyerName;
    private String buyerType;
    private String verificationStatus;
    private String commodityName;

    // Split-Lot Volumes
    private double totalLotKg;
    private double buyerVolumeKg;
    private double mandiVolumeKg;
    private int buyerCapacityKg;

    // Distances
    private double distanceToMandiKm;
    private double distanceToBuyerKm;

    // Baseline: 100% Mandi Auction Path
    private BigDecimal mandiModalPricePerKg;
    private BigDecimal mandiGrossRevenue;
    private BigDecimal mandiTransportCost;
    private BigDecimal mandiApmcCessAndCommission;
    private BigDecimal mandiNetEarnings;

    // Hybrid Strategy: Partial En-Route Sale + Mandi Remainder
    private BigDecimal directAgreedPricePerKg;
    private BigDecimal buyerPortionGrossRevenue;
    private BigDecimal mandiPortionGrossRevenue;
    private BigDecimal hybridTotalGrossRevenue;
    private BigDecimal hybridTransportCost;
    private BigDecimal hybridMandiCess; // APMC cess on remaining volume only
    private BigDecimal hybridNetEarnings;

    // Financial Advantage
    private BigDecimal netFarmerAdvantage;
    private boolean isDirectDealBetter;
    private BigDecimal grossRevenueBoost;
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

    public double getTotalLotKg() {
        return totalLotKg;
    }

    public void setTotalLotKg(double totalLotKg) {
        this.totalLotKg = totalLotKg;
    }

    public double getBuyerVolumeKg() {
        return buyerVolumeKg;
    }

    public void setBuyerVolumeKg(double buyerVolumeKg) {
        this.buyerVolumeKg = buyerVolumeKg;
    }

    public double getMandiVolumeKg() {
        return mandiVolumeKg;
    }

    public void setMandiVolumeKg(double mandiVolumeKg) {
        this.mandiVolumeKg = mandiVolumeKg;
    }

    public int getBuyerCapacityKg() {
        return buyerCapacityKg;
    }

    public void setBuyerCapacityKg(int buyerCapacityKg) {
        this.buyerCapacityKg = buyerCapacityKg;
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

    public BigDecimal getBuyerPortionGrossRevenue() {
        return buyerPortionGrossRevenue;
    }

    public void setBuyerPortionGrossRevenue(BigDecimal buyerPortionGrossRevenue) {
        this.buyerPortionGrossRevenue = buyerPortionGrossRevenue;
    }

    public BigDecimal getMandiPortionGrossRevenue() {
        return mandiPortionGrossRevenue;
    }

    public void setMandiPortionGrossRevenue(BigDecimal mandiPortionGrossRevenue) {
        this.mandiPortionGrossRevenue = mandiPortionGrossRevenue;
    }

    public BigDecimal getHybridTotalGrossRevenue() {
        return hybridTotalGrossRevenue;
    }

    public void setHybridTotalGrossRevenue(BigDecimal hybridTotalGrossRevenue) {
        this.hybridTotalGrossRevenue = hybridTotalGrossRevenue;
    }

    public BigDecimal getHybridTransportCost() {
        return hybridTransportCost;
    }

    public void setHybridTransportCost(BigDecimal hybridTransportCost) {
        this.hybridTransportCost = hybridTransportCost;
    }

    public BigDecimal getHybridMandiCess() {
        return hybridMandiCess;
    }

    public void setHybridMandiCess(BigDecimal hybridMandiCess) {
        this.hybridMandiCess = hybridMandiCess;
    }

    public BigDecimal getHybridNetEarnings() {
        return hybridNetEarnings;
    }

    public void setHybridNetEarnings(BigDecimal hybridNetEarnings) {
        this.hybridNetEarnings = hybridNetEarnings;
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

    public BigDecimal getGrossRevenueBoost() {
        return grossRevenueBoost;
    }

    public void setGrossRevenueBoost(BigDecimal grossRevenueBoost) {
        this.grossRevenueBoost = grossRevenueBoost;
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

    // Backward-compatible getters for previous fields
    public double getQuantityKg() {
        return totalLotKg;
    }

    public BigDecimal getDirectGrossRevenue() {
        return hybridTotalGrossRevenue;
    }

    public BigDecimal getDirectTransportCost() {
        return hybridTransportCost;
    }

    public BigDecimal getDirectCommission() {
        return hybridMandiCess;
    }

    public BigDecimal getDirectNetEarnings() {
        return hybridNetEarnings;
    }

    public BigDecimal getGrossRevenueDifference() {
        return grossRevenueBoost;
    }

    public BigDecimal getTransportCostSavings() {
        return BigDecimal.ZERO;
    }

    public double getFuelSavingsDistanceKm() {
        return Math.max(0, distanceToMandiKm - distanceToBuyerKm);
    }
}
