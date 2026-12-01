package com.mandiwise.scheme.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SchemeDetailDto extends SchemeDto {

    private String description;
    private List<String> requiredDocuments = new ArrayList<>();
    private List<String> applicationSteps = new ArrayList<>();
    private BigDecimal maxLandAreaAcres;
    private BigDecimal minLandAreaAcres;
    private String eligibleFarmerCategories;
    private String eligibleIrrigationTypes;
    private String applicableSeasons;
    private String targetDistricts;
    private String targetCrops;

    public SchemeDetailDto() {}

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getRequiredDocuments() { return requiredDocuments; }
    public void setRequiredDocuments(List<String> requiredDocuments) { this.requiredDocuments = requiredDocuments; }

    public List<String> getApplicationSteps() { return applicationSteps; }
    public void setApplicationSteps(List<String> applicationSteps) { this.applicationSteps = applicationSteps; }

    public BigDecimal getMaxLandAreaAcres() { return maxLandAreaAcres; }
    public void setMaxLandAreaAcres(BigDecimal maxLandAreaAcres) { this.maxLandAreaAcres = maxLandAreaAcres; }

    public BigDecimal getMinLandAreaAcres() { return minLandAreaAcres; }
    public void setMinLandAreaAcres(BigDecimal minLandAreaAcres) { this.minLandAreaAcres = minLandAreaAcres; }

    public String getEligibleFarmerCategories() { return eligibleFarmerCategories; }
    public void setEligibleFarmerCategories(String eligibleFarmerCategories) { this.eligibleFarmerCategories = eligibleFarmerCategories; }

    public String getEligibleIrrigationTypes() { return eligibleIrrigationTypes; }
    public void setEligibleIrrigationTypes(String eligibleIrrigationTypes) { this.eligibleIrrigationTypes = eligibleIrrigationTypes; }

    public String getApplicableSeasons() { return applicableSeasons; }
    public void setApplicableSeasons(String applicableSeasons) { this.applicableSeasons = applicableSeasons; }

    public String getTargetDistricts() { return targetDistricts; }
    public void setTargetDistricts(String targetDistricts) { this.targetDistricts = targetDistricts; }

    public String getTargetCrops() { return targetCrops; }
    public void setTargetCrops(String targetCrops) { this.targetCrops = targetCrops; }
}
