package com.mandiwise.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DistrictPriceHighlightDto {

    private String commodityName;
    private String marketName;
    private String district;
    private BigDecimal modalPrice;
    private LocalDate observationDate;
    private String freshnessStatus;
    private String sourceLabel;
    private boolean districtMatched;

    public DistrictPriceHighlightDto() {}

    public String getCommodityName() { return commodityName; }
    public void setCommodityName(String commodityName) { this.commodityName = commodityName; }

    public String getMarketName() { return marketName; }
    public void setMarketName(String marketName) { this.marketName = marketName; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public BigDecimal getModalPrice() { return modalPrice; }
    public void setModalPrice(BigDecimal modalPrice) { this.modalPrice = modalPrice; }

    public LocalDate getObservationDate() { return observationDate; }
    public void setObservationDate(LocalDate observationDate) { this.observationDate = observationDate; }

    public String getFreshnessStatus() { return freshnessStatus; }
    public void setFreshnessStatus(String freshnessStatus) { this.freshnessStatus = freshnessStatus; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public boolean isDistrictMatched() { return districtMatched; }
    public void setDistrictMatched(boolean districtMatched) { this.districtMatched = districtMatched; }
}
