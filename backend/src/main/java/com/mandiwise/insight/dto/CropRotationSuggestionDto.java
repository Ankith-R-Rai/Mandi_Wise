package com.mandiwise.insight.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class CropRotationSuggestionDto {

    private String slug;
    private String recommendedNextCrop;
    private String recommendedFamily;
    private int suitabilityScore;
    private int compositeScore;
    private int agronomyScore;
    private int weatherScore;
    private int profitScore;
    private String weatherFitSummary;
    private String priceBasisType;
    private String priceBasisLabel;
    private BigDecimal estimatedPricePerQuintal;
    private BigDecimal expectedYieldMinQAcre;
    private BigDecimal expectedYieldMaxQAcre;
    private BigDecimal estimatedCostPerAcre;
    private BigDecimal estimatedNetMinPerAcre;
    private BigDecimal estimatedNetMaxPerAcre;
    private BigDecimal estimatedTotalNetMinForFarm;
    private BigDecimal estimatedTotalNetMaxForFarm;
    private String economicSourceLabel;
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

    public int getCompositeScore() { return compositeScore; }
    public void setCompositeScore(int compositeScore) { this.compositeScore = compositeScore; }

    public int getAgronomyScore() { return agronomyScore; }
    public void setAgronomyScore(int agronomyScore) { this.agronomyScore = agronomyScore; }

    public int getWeatherScore() { return weatherScore; }
    public void setWeatherScore(int weatherScore) { this.weatherScore = weatherScore; }

    public int getProfitScore() { return profitScore; }
    public void setProfitScore(int profitScore) { this.profitScore = profitScore; }

    public String getWeatherFitSummary() { return weatherFitSummary; }
    public void setWeatherFitSummary(String weatherFitSummary) { this.weatherFitSummary = weatherFitSummary; }

    public String getPriceBasisType() { return priceBasisType; }
    public void setPriceBasisType(String priceBasisType) { this.priceBasisType = priceBasisType; }

    public String getPriceBasisLabel() { return priceBasisLabel; }
    public void setPriceBasisLabel(String priceBasisLabel) { this.priceBasisLabel = priceBasisLabel; }

    public BigDecimal getEstimatedPricePerQuintal() { return estimatedPricePerQuintal; }
    public void setEstimatedPricePerQuintal(BigDecimal estimatedPricePerQuintal) { this.estimatedPricePerQuintal = estimatedPricePerQuintal; }

    public BigDecimal getExpectedYieldMinQAcre() { return expectedYieldMinQAcre; }
    public void setExpectedYieldMinQAcre(BigDecimal expectedYieldMinQAcre) { this.expectedYieldMinQAcre = expectedYieldMinQAcre; }

    public BigDecimal getExpectedYieldMaxQAcre() { return expectedYieldMaxQAcre; }
    public void setExpectedYieldMaxQAcre(BigDecimal expectedYieldMaxQAcre) { this.expectedYieldMaxQAcre = expectedYieldMaxQAcre; }

    public BigDecimal getEstimatedCostPerAcre() { return estimatedCostPerAcre; }
    public void setEstimatedCostPerAcre(BigDecimal estimatedCostPerAcre) { this.estimatedCostPerAcre = estimatedCostPerAcre; }

    public BigDecimal getEstimatedNetMinPerAcre() { return estimatedNetMinPerAcre; }
    public void setEstimatedNetMinPerAcre(BigDecimal estimatedNetMinPerAcre) { this.estimatedNetMinPerAcre = estimatedNetMinPerAcre; }

    public BigDecimal getEstimatedNetMaxPerAcre() { return estimatedNetMaxPerAcre; }
    public void setEstimatedNetMaxPerAcre(BigDecimal estimatedNetMaxPerAcre) { this.estimatedNetMaxPerAcre = estimatedNetMaxPerAcre; }

    public BigDecimal getEstimatedTotalNetMinForFarm() { return estimatedTotalNetMinForFarm; }
    public void setEstimatedTotalNetMinForFarm(BigDecimal estimatedTotalNetMinForFarm) { this.estimatedTotalNetMinForFarm = estimatedTotalNetMinForFarm; }

    public BigDecimal getEstimatedTotalNetMaxForFarm() { return estimatedTotalNetMaxForFarm; }
    public void setEstimatedTotalNetMaxForFarm(BigDecimal estimatedTotalNetMaxForFarm) { this.estimatedTotalNetMaxForFarm = estimatedTotalNetMaxForFarm; }

    public String getEconomicSourceLabel() { return economicSourceLabel; }
    public void setEconomicSourceLabel(String economicSourceLabel) { this.economicSourceLabel = economicSourceLabel; }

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
