package com.mandiwise.dashboard.dto;

import com.mandiwise.farmer.dto.FarmResponse;
import com.mandiwise.farmer.dto.FarmerProfileResponse;
import com.mandiwise.insight.dto.CropRotationSuggestionDto;
import com.mandiwise.insight.dto.DistrictWeatherSnapshotDto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class FarmerDashboardResponseDto {

    private FarmerProfileResponse profile;
    private List<FarmResponse> farms = new ArrayList<>();
    private String activeDistrict;
    private BigDecimal totalLandAreaAcres = BigDecimal.ZERO;
    private List<RecommendationLogDto> recentRecommendations = new ArrayList<>();
    private List<QualityAssessmentLogDto> recentQualityChecks = new ArrayList<>();
    private DistrictWeatherSnapshotDto districtWeather;
    private List<DistrictPriceHighlightDto> districtMarketHighlights = new ArrayList<>();
    private int eligibleSchemesCount;
    private int totalSchemesCount;
    private CropRotationSuggestionDto topNextCrop;
    private String dataAttributionNote;

    public FarmerDashboardResponseDto() {}

    public FarmerProfileResponse getProfile() { return profile; }
    public void setProfile(FarmerProfileResponse profile) { this.profile = profile; }

    public List<FarmResponse> getFarms() { return farms; }
    public void setFarms(List<FarmResponse> farms) { this.farms = farms; }

    public String getActiveDistrict() { return activeDistrict; }
    public void setActiveDistrict(String activeDistrict) { this.activeDistrict = activeDistrict; }

    public BigDecimal getTotalLandAreaAcres() { return totalLandAreaAcres; }
    public void setTotalLandAreaAcres(BigDecimal totalLandAreaAcres) { this.totalLandAreaAcres = totalLandAreaAcres; }

    public List<RecommendationLogDto> getRecentRecommendations() { return recentRecommendations; }
    public void setRecentRecommendations(List<RecommendationLogDto> recentRecommendations) { this.recentRecommendations = recentRecommendations; }

    public List<QualityAssessmentLogDto> getRecentQualityChecks() { return recentQualityChecks; }
    public void setRecentQualityChecks(List<QualityAssessmentLogDto> recentQualityChecks) { this.recentQualityChecks = recentQualityChecks; }

    public DistrictWeatherSnapshotDto getDistrictWeather() { return districtWeather; }
    public void setDistrictWeather(DistrictWeatherSnapshotDto districtWeather) { this.districtWeather = districtWeather; }

    public List<DistrictPriceHighlightDto> getDistrictMarketHighlights() { return districtMarketHighlights; }
    public void setDistrictMarketHighlights(List<DistrictPriceHighlightDto> districtMarketHighlights) { this.districtMarketHighlights = districtMarketHighlights; }

    public int getEligibleSchemesCount() { return eligibleSchemesCount; }
    public void setEligibleSchemesCount(int eligibleSchemesCount) { this.eligibleSchemesCount = eligibleSchemesCount; }

    public int getTotalSchemesCount() { return totalSchemesCount; }
    public void setTotalSchemesCount(int totalSchemesCount) { this.totalSchemesCount = totalSchemesCount; }

    public CropRotationSuggestionDto getTopNextCrop() { return topNextCrop; }
    public void setTopNextCrop(CropRotationSuggestionDto topNextCrop) { this.topNextCrop = topNextCrop; }

    public String getDataAttributionNote() { return dataAttributionNote; }
    public void setDataAttributionNote(String dataAttributionNote) { this.dataAttributionNote = dataAttributionNote; }
}
