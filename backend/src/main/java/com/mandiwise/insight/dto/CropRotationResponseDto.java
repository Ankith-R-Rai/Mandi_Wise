package com.mandiwise.insight.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CropRotationResponseDto {

    private String previousCrop;
    private String previousCropFamily;
    private String sortBy;
    private BigDecimal landAreaAcres;
    private DistrictWeatherSnapshotDto weatherSnapshot;
    private List<CropRotationSuggestionDto> suggestions = new ArrayList<>();
    private List<String> missingContextWarnings = new ArrayList<>();
    private String advisoryDisclaimer;

    public CropRotationResponseDto() {}

    public String getPreviousCrop() { return previousCrop; }
    public void setPreviousCrop(String previousCrop) { this.previousCrop = previousCrop; }

    public String getPreviousCropFamily() { return previousCropFamily; }
    public void setPreviousCropFamily(String previousCropFamily) { this.previousCropFamily = previousCropFamily; }

    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }

    public BigDecimal getLandAreaAcres() { return landAreaAcres; }
    public void setLandAreaAcres(BigDecimal landAreaAcres) { this.landAreaAcres = landAreaAcres; }

    public DistrictWeatherSnapshotDto getWeatherSnapshot() { return weatherSnapshot; }
    public void setWeatherSnapshot(DistrictWeatherSnapshotDto weatherSnapshot) { this.weatherSnapshot = weatherSnapshot; }

    public List<CropRotationSuggestionDto> getSuggestions() { return suggestions; }
    public void setSuggestions(List<CropRotationSuggestionDto> suggestions) { this.suggestions = suggestions; }

    public List<String> getMissingContextWarnings() { return missingContextWarnings; }
    public void setMissingContextWarnings(List<String> missingContextWarnings) { this.missingContextWarnings = missingContextWarnings; }

    public String getAdvisoryDisclaimer() { return advisoryDisclaimer; }
    public void setAdvisoryDisclaimer(String advisoryDisclaimer) { this.advisoryDisclaimer = advisoryDisclaimer; }
}
