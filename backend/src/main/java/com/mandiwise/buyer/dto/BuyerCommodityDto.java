package com.mandiwise.buyer.dto;

import java.math.BigDecimal;

public class BuyerCommodityDto {

    private String commodityName;
    private String normalizedName;
    private int buyingCapacityKg;
    private BigDecimal quotedPricePerKg;
    private BigDecimal mandiPriceBenchmarkPerKg;
    private BigDecimal retailMarketPricePerKg;
    private BigDecimal premiumOverMandiPerKg;
    private String minGradeAccepted;

    public BuyerCommodityDto() {}

    public BuyerCommodityDto(String commodityName, String normalizedName, int buyingCapacityKg,
                             BigDecimal quotedPricePerKg, BigDecimal mandiPriceBenchmarkPerKg,
                             BigDecimal retailMarketPricePerKg, String minGradeAccepted) {
        this.commodityName = commodityName;
        this.normalizedName = normalizedName;
        this.buyingCapacityKg = buyingCapacityKg;
        this.quotedPricePerKg = quotedPricePerKg;
        this.mandiPriceBenchmarkPerKg = mandiPriceBenchmarkPerKg;
        this.retailMarketPricePerKg = retailMarketPricePerKg;
        this.minGradeAccepted = minGradeAccepted;
        if (quotedPricePerKg != null && mandiPriceBenchmarkPerKg != null) {
            this.premiumOverMandiPerKg = quotedPricePerKg.subtract(mandiPriceBenchmarkPerKg);
        }
    }

    public String getCommodityName() {
        return commodityName;
    }

    public void setCommodityName(String commodityName) {
        this.commodityName = commodityName;
    }

    public String getNormalizedName() {
        return normalizedName;
    }

    public void setNormalizedName(String normalizedName) {
        this.normalizedName = normalizedName;
    }

    public int getBuyingCapacityKg() {
        return buyingCapacityKg;
    }

    public void setBuyingCapacityKg(int buyingCapacityKg) {
        this.buyingCapacityKg = buyingCapacityKg;
    }

    public BigDecimal getQuotedPricePerKg() {
        return quotedPricePerKg;
    }

    public void setQuotedPricePerKg(BigDecimal quotedPricePerKg) {
        this.quotedPricePerKg = quotedPricePerKg;
    }

    public BigDecimal getMandiPriceBenchmarkPerKg() {
        return mandiPriceBenchmarkPerKg;
    }

    public void setMandiPriceBenchmarkPerKg(BigDecimal mandiPriceBenchmarkPerKg) {
        this.mandiPriceBenchmarkPerKg = mandiPriceBenchmarkPerKg;
    }

    public BigDecimal getRetailMarketPricePerKg() {
        return retailMarketPricePerKg;
    }

    public void setRetailMarketPricePerKg(BigDecimal retailMarketPricePerKg) {
        this.retailMarketPricePerKg = retailMarketPricePerKg;
    }

    public BigDecimal getPremiumOverMandiPerKg() {
        return premiumOverMandiPerKg;
    }

    public void setPremiumOverMandiPerKg(BigDecimal premiumOverMandiPerKg) {
        this.premiumOverMandiPerKg = premiumOverMandiPerKg;
    }

    public String getMinGradeAccepted() {
        return minGradeAccepted;
    }

    public void setMinGradeAccepted(String minGradeAccepted) {
        this.minGradeAccepted = minGradeAccepted;
    }
}
