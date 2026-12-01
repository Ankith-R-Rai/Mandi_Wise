package com.mandiwise.insight.dto;

import java.time.OffsetDateTime;

public class DistrictWeatherSnapshotDto {

    private String district;
    private double avgTempMinC;
    private double avgTempMaxC;
    private double totalRain14dMm;
    private int rainyDaysCount;
    private String outlookWindowLabel;
    private boolean liveForecast;
    private String sourceLabel;
    private String sourceUrl;
    private OffsetDateTime retrievedAt;

    public DistrictWeatherSnapshotDto() {}

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public double getAvgTempMinC() { return avgTempMinC; }
    public void setAvgTempMinC(double avgTempMinC) { this.avgTempMinC = avgTempMinC; }

    public double getAvgTempMaxC() { return avgTempMaxC; }
    public void setAvgTempMaxC(double avgTempMaxC) { this.avgTempMaxC = avgTempMaxC; }

    public double getTotalRain14dMm() { return totalRain14dMm; }
    public void setTotalRain14dMm(double totalRain14dMm) { this.totalRain14dMm = totalRain14dMm; }

    public int getRainyDaysCount() { return rainyDaysCount; }
    public void setRainyDaysCount(int rainyDaysCount) { this.rainyDaysCount = rainyDaysCount; }

    public String getOutlookWindowLabel() { return outlookWindowLabel; }
    public void setOutlookWindowLabel(String outlookWindowLabel) { this.outlookWindowLabel = outlookWindowLabel; }

    public boolean isLiveForecast() { return liveForecast; }
    public void setLiveForecast(boolean liveForecast) { this.liveForecast = liveForecast; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public OffsetDateTime getRetrievedAt() { return retrievedAt; }
    public void setRetrievedAt(OffsetDateTime retrievedAt) { this.retrievedAt = retrievedAt; }
}
