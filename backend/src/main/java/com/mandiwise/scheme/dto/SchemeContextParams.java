package com.mandiwise.scheme.dto;

import java.math.BigDecimal;

public class SchemeContextParams {

    private String district;
    private BigDecimal landAreaAcres;
    private String farmerCategory;
    private String irrigationType;
    private String season;
    private String crop;

    public SchemeContextParams() {}

    public SchemeContextParams(String district, BigDecimal landAreaAcres, String farmerCategory,
                               String irrigationType, String season, String crop) {
        this.district = district;
        this.landAreaAcres = landAreaAcres;
        this.farmerCategory = farmerCategory;
        this.irrigationType = irrigationType;
        this.season = season;
        this.crop = crop;
    }

    public boolean isAllEmpty() {
        return isBlank(district)
                && landAreaAcres == null
                && isBlank(farmerCategory)
                && isBlank(irrigationType)
                && isBlank(season)
                && isBlank(crop);
    }

    private boolean isBlank(String val) {
        return val == null || val.isBlank();
    }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public BigDecimal getLandAreaAcres() { return landAreaAcres; }
    public void setLandAreaAcres(BigDecimal landAreaAcres) { this.landAreaAcres = landAreaAcres; }

    public String getFarmerCategory() { return farmerCategory; }
    public void setFarmerCategory(String farmerCategory) { this.farmerCategory = farmerCategory; }

    public String getIrrigationType() { return irrigationType; }
    public void setIrrigationType(String irrigationType) { this.irrigationType = irrigationType; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public String getCrop() { return crop; }
    public void setCrop(String crop) { this.crop = crop; }
}
