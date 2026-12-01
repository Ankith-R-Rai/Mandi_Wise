package com.mandiwise.insight.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "crop_rotation_rules")
public class CropRotationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(name = "previous_crop_normalized", nullable = false, length = 120)
    private String previousCropNormalized;

    @Column(name = "previous_crop_family", nullable = false, length = 80)
    private String previousCropFamily;

    @Column(name = "recommended_next_crop", nullable = false, length = 120)
    private String recommendedNextCrop;

    @Column(name = "recommended_family", nullable = false, length = 80)
    private String recommendedFamily;

    @Column(name = "suitable_soil_types", nullable = false, length = 255)
    private String suitableSoilTypes = "ALL";

    @Column(name = "suitable_seasons", nullable = false, length = 120)
    private String suitableSeasons = "ALL";

    @Column(name = "suitable_irrigation_types", nullable = false, length = 255)
    private String suitableIrrigationTypes = "ALL";

    @Column(name = "priority_rank", nullable = false)
    private int priorityRank = 1;

    @Column(name = "agronomic_rationale", nullable = false, columnDefinition = "TEXT")
    private String agronomicRationale;

    @Column(name = "soil_benefit_summary", nullable = false, columnDefinition = "TEXT")
    private String soilBenefitSummary;

    @Column(name = "cautions_and_limitations", nullable = false, columnDefinition = "TEXT")
    private String cautionsAndLimitations;

    @Column(name = "source_label", nullable = false, length = 180)
    private String sourceLabel;

    @Column(name = "last_verified_at", nullable = false)
    private OffsetDateTime lastVerifiedAt = OffsetDateTime.now();

    @Column(name = "ideal_temp_min_c", precision = 5, scale = 2)
    private BigDecimal idealTempMinC;

    @Column(name = "ideal_temp_max_c", precision = 5, scale = 2)
    private BigDecimal idealTempMaxC;

    @Column(name = "ideal_rain_14d_min_mm", precision = 6, scale = 2)
    private BigDecimal idealRain14dMinMm;

    @Column(name = "ideal_rain_14d_max_mm", precision = 6, scale = 2)
    private BigDecimal idealRain14dMaxMm;

    @Column(name = "price_basis_type", nullable = false, length = 40)
    private String priceBasisType = "MARKET_LINKED_ESTIMATE";

    @Column(name = "tracked_commodity_name", length = 80)
    private String trackedCommodityName;

    @Column(name = "reference_price_per_quintal", precision = 10, scale = 2)
    private BigDecimal referencePricePerQuintal;

    @Column(name = "expected_yield_min_q_acre", precision = 8, scale = 2)
    private BigDecimal expectedYieldMinQAcre;

    @Column(name = "expected_yield_max_q_acre", precision = 8, scale = 2)
    private BigDecimal expectedYieldMaxQAcre;

    @Column(name = "estimated_cost_per_acre", precision = 12, scale = 2)
    private BigDecimal estimatedCostPerAcre;

    @Column(name = "economic_source_label", length = 200)
    private String economicSourceLabel;

    public CropRotationRule() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getPreviousCropNormalized() { return previousCropNormalized; }
    public void setPreviousCropNormalized(String previousCropNormalized) { this.previousCropNormalized = previousCropNormalized; }

    public String getPreviousCropFamily() { return previousCropFamily; }
    public void setPreviousCropFamily(String previousCropFamily) { this.previousCropFamily = previousCropFamily; }

    public String getRecommendedNextCrop() { return recommendedNextCrop; }
    public void setRecommendedNextCrop(String recommendedNextCrop) { this.recommendedNextCrop = recommendedNextCrop; }

    public String getRecommendedFamily() { return recommendedFamily; }
    public void setRecommendedFamily(String recommendedFamily) { this.recommendedFamily = recommendedFamily; }

    public String getSuitableSoilTypes() { return suitableSoilTypes; }
    public void setSuitableSoilTypes(String suitableSoilTypes) { this.suitableSoilTypes = suitableSoilTypes; }

    public String getSuitableSeasons() { return suitableSeasons; }
    public void setSuitableSeasons(String suitableSeasons) { this.suitableSeasons = suitableSeasons; }

    public String getSuitableIrrigationTypes() { return suitableIrrigationTypes; }
    public void setSuitableIrrigationTypes(String suitableIrrigationTypes) { this.suitableIrrigationTypes = suitableIrrigationTypes; }

    public int getPriorityRank() { return priorityRank; }
    public void setPriorityRank(int priorityRank) { this.priorityRank = priorityRank; }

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

    public BigDecimal getIdealTempMinC() { return idealTempMinC; }
    public void setIdealTempMinC(BigDecimal idealTempMinC) { this.idealTempMinC = idealTempMinC; }

    public BigDecimal getIdealTempMaxC() { return idealTempMaxC; }
    public void setIdealTempMaxC(BigDecimal idealTempMaxC) { this.idealTempMaxC = idealTempMaxC; }

    public BigDecimal getIdealRain14dMinMm() { return idealRain14dMinMm; }
    public void setIdealRain14dMinMm(BigDecimal idealRain14dMinMm) { this.idealRain14dMinMm = idealRain14dMinMm; }

    public BigDecimal getIdealRain14dMaxMm() { return idealRain14dMaxMm; }
    public void setIdealRain14dMaxMm(BigDecimal idealRain14dMaxMm) { this.idealRain14dMaxMm = idealRain14dMaxMm; }

    public String getPriceBasisType() { return priceBasisType; }
    public void setPriceBasisType(String priceBasisType) { this.priceBasisType = priceBasisType; }

    public String getTrackedCommodityName() { return trackedCommodityName; }
    public void setTrackedCommodityName(String trackedCommodityName) { this.trackedCommodityName = trackedCommodityName; }

    public BigDecimal getReferencePricePerQuintal() { return referencePricePerQuintal; }
    public void setReferencePricePerQuintal(BigDecimal referencePricePerQuintal) { this.referencePricePerQuintal = referencePricePerQuintal; }

    public BigDecimal getExpectedYieldMinQAcre() { return expectedYieldMinQAcre; }
    public void setExpectedYieldMinQAcre(BigDecimal expectedYieldMinQAcre) { this.expectedYieldMinQAcre = expectedYieldMinQAcre; }

    public BigDecimal getExpectedYieldMaxQAcre() { return expectedYieldMaxQAcre; }
    public void setExpectedYieldMaxQAcre(BigDecimal expectedYieldMaxQAcre) { this.expectedYieldMaxQAcre = expectedYieldMaxQAcre; }

    public BigDecimal getEstimatedCostPerAcre() { return estimatedCostPerAcre; }
    public void setEstimatedCostPerAcre(BigDecimal estimatedCostPerAcre) { this.estimatedCostPerAcre = estimatedCostPerAcre; }

    public String getEconomicSourceLabel() { return economicSourceLabel; }
    public void setEconomicSourceLabel(String economicSourceLabel) { this.economicSourceLabel = economicSourceLabel; }
}
