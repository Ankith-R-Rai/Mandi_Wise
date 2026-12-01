package com.mandiwise.scheme.dto;

import java.math.BigDecimal;

public class FarmerContextSnapshotDto {

    private boolean hasFarmProfile;
    private String district;
    private String taluk;
    private BigDecimal landAreaAcres;
    private String preferredLanguage;

    public FarmerContextSnapshotDto() {}

    public FarmerContextSnapshotDto(boolean hasFarmProfile, String district, String taluk,
                                    BigDecimal landAreaAcres, String preferredLanguage) {
        this.hasFarmProfile = hasFarmProfile;
        this.district = district;
        this.taluk = taluk;
        this.landAreaAcres = landAreaAcres;
        this.preferredLanguage = preferredLanguage;
    }

    public boolean isHasFarmProfile() { return hasFarmProfile; }
    public void setHasFarmProfile(boolean hasFarmProfile) { this.hasFarmProfile = hasFarmProfile; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getTaluk() { return taluk; }
    public void setTaluk(String taluk) { this.taluk = taluk; }

    public BigDecimal getLandAreaAcres() { return landAreaAcres; }
    public void setLandAreaAcres(BigDecimal landAreaAcres) { this.landAreaAcres = landAreaAcres; }

    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
}
