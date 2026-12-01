package com.mandiwise.scheme.entity;

import com.mandiwise.market.entity.DataSource;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "government_schemes")
public class GovernmentScheme {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(nullable = false, length = 220)
    private String name;

    @Column(name = "short_summary", nullable = false, columnDefinition = "TEXT")
    private String shortSummary;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(name = "administering_department", nullable = false, length = 180)
    private String administeringDepartment;

    @Column(nullable = false, length = 30)
    private String level; // CENTRAL, STATE, DISTRICT, OTHER

    @Column(length = 100)
    private String state = "Karnataka";

    @Column(name = "eligibility_summary", nullable = false, columnDefinition = "TEXT")
    private String eligibilitySummary;

    @Column(name = "additional_conditions_text", columnDefinition = "TEXT")
    private String additionalConditionsText;

    @Column(name = "benefits_summary", nullable = false, columnDefinition = "TEXT")
    private String benefitsSummary;

    @Column(name = "required_documents", nullable = false, columnDefinition = "TEXT")
    private String requiredDocuments;

    @Column(name = "application_steps", nullable = false, columnDefinition = "TEXT")
    private String applicationSteps;

    @Column(name = "application_url", columnDefinition = "TEXT")
    private String applicationUrl;

    @Column(name = "max_land_area_acres", precision = 10, scale = 2)
    private BigDecimal maxLandAreaAcres;

    @Column(name = "min_land_area_acres", precision = 10, scale = 2)
    private BigDecimal minLandAreaAcres;

    @Column(name = "eligible_farmer_categories", nullable = false, length = 255)
    private String eligibleFarmerCategories = "ALL";

    @Column(name = "eligible_irrigation_types", nullable = false, length = 255)
    private String eligibleIrrigationTypes = "ALL";

    @Column(name = "applicable_seasons", nullable = false, length = 120)
    private String applicableSeasons = "ALL";

    @Column(name = "target_districts", nullable = false, columnDefinition = "TEXT")
    private String targetDistricts = "ALL";

    @Column(name = "target_crops", nullable = false, columnDefinition = "TEXT")
    private String targetCrops = "ALL";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id")
    private DataSource source;

    @Column(name = "official_source_label", nullable = false, length = 180)
    private String officialSourceLabel;

    @Column(name = "last_verified_at", nullable = false)
    private OffsetDateTime lastVerifiedAt = OffsetDateTime.now();

    @Column(name = "deadline_text", length = 120)
    private String deadlineText;

    @Column(name = "scheme_status", nullable = false, length = 30)
    private String schemeStatus = "ACTIVE"; // ACTIVE, INACTIVE, UNDER_REVIEW, UNKNOWN

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public GovernmentScheme() {}

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (lastVerifiedAt == null) lastVerifiedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getShortSummary() { return shortSummary; }
    public void setShortSummary(String shortSummary) { this.shortSummary = shortSummary; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getAdministeringDepartment() { return administeringDepartment; }
    public void setAdministeringDepartment(String administeringDepartment) { this.administeringDepartment = administeringDepartment; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getEligibilitySummary() { return eligibilitySummary; }
    public void setEligibilitySummary(String eligibilitySummary) { this.eligibilitySummary = eligibilitySummary; }

    public String getAdditionalConditionsText() { return additionalConditionsText; }
    public void setAdditionalConditionsText(String additionalConditionsText) { this.additionalConditionsText = additionalConditionsText; }

    public String getBenefitsSummary() { return benefitsSummary; }
    public void setBenefitsSummary(String benefitsSummary) { this.benefitsSummary = benefitsSummary; }

    public String getRequiredDocuments() { return requiredDocuments; }
    public void setRequiredDocuments(String requiredDocuments) { this.requiredDocuments = requiredDocuments; }

    public String getApplicationSteps() { return applicationSteps; }
    public void setApplicationSteps(String applicationSteps) { this.applicationSteps = applicationSteps; }

    public String getApplicationUrl() { return applicationUrl; }
    public void setApplicationUrl(String applicationUrl) { this.applicationUrl = applicationUrl; }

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

    public DataSource getSource() { return source; }
    public void setSource(DataSource source) { this.source = source; }

    public String getOfficialSourceLabel() { return officialSourceLabel; }
    public void setOfficialSourceLabel(String officialSourceLabel) { this.officialSourceLabel = officialSourceLabel; }

    public OffsetDateTime getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(OffsetDateTime lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }

    public String getDeadlineText() { return deadlineText; }
    public void setDeadlineText(String deadlineText) { this.deadlineText = deadlineText; }

    public String getSchemeStatus() { return schemeStatus; }
    public void setSchemeStatus(String schemeStatus) { this.schemeStatus = schemeStatus; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
