package com.mandiwise.insight.dto;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class CropRotationSuggestionDto {

    private String slug;
    private String recommendedNextCrop;
    private String recommendedFamily;
    private int suitabilityScore;
    private List<String> matchedConditions = new ArrayList<>();
    private String agronomicRationale;
    private String soilBenefitSummary;
    private String cautionsAndLimitations;
    private String sourceLabel;
    private OffsetDateTime lastVerifiedAt;

    public CropRotationSuggestionDto() {}

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getRecommendedNextCrop() { return recommendedNextCrop; }
    public void setRecommendedNextCrop(String recommendedNextCrop) { this.recommendedNextCrop = recommendedNextCrop; }

    public String getRecommendedFamily() { return recommendedFamily; }
    public void setRecommendedFamily(String recommendedFamily) { this.recommendedFamily = recommendedFamily; }

    public int getSuitabilityScore() { return suitabilityScore; }
    public void setSuitabilityScore(int suitabilityScore) { this.suitabilityScore = suitabilityScore; }

    public List<String> getMatchedConditions() { return matchedConditions; }
    public void setMatchedConditions(List<String> matchedConditions) { this.matchedConditions = matchedConditions; }

    public String getAgronomicRationale() { return agronomicRationale; }
    public void setAgronomicRationale(String agronomicRationale) { this.agronomicRationale = agronomicRationale; }

    public String getSoilBenefitSummary() { return soilBenefitSummary; }
    public void setSoilBenefitSummary(String soilBenefitSummary) { this.soilBenefitSummary = soilBenefitSummary; }

    public String getCautionsAndLimitations() { return cautionsAndLimitations; }
    public void setCautionsAndLimitations(String cautionsAndLimitations) { this.cautionsAndLimitations = cautionsAndLimitations; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public OffsetDateTime getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(OffsetDateTime lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }
}
