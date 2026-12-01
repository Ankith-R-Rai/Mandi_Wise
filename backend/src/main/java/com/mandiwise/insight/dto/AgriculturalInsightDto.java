package com.mandiwise.insight.dto;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AgriculturalInsightDto {

    private UUID id;
    private String slug;
    private String title;
    private String category;
    private String summary;
    private String content;
    private String district;
    private boolean districtSpecific;
    private boolean personalizedMatch;
    private String reliabilityTier;
    private String publicationStatus;
    private String sourceLabel;
    private String sourceUrl;
    private OffsetDateTime lastVerifiedAt;
    private boolean outdated;
    private List<String> commodities = new ArrayList<>();
    private String applicableSoilTypes;
    private String applicableSeasons;

    public AgriculturalInsightDto() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public boolean isDistrictSpecific() { return districtSpecific; }
    public void setDistrictSpecific(boolean districtSpecific) { this.districtSpecific = districtSpecific; }

    public boolean isPersonalizedMatch() { return personalizedMatch; }
    public void setPersonalizedMatch(boolean personalizedMatch) { this.personalizedMatch = personalizedMatch; }

    public String getReliabilityTier() { return reliabilityTier; }
    public void setReliabilityTier(String reliabilityTier) { this.reliabilityTier = reliabilityTier; }

    public String getPublicationStatus() { return publicationStatus; }
    public void setPublicationStatus(String publicationStatus) { this.publicationStatus = publicationStatus; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public OffsetDateTime getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(OffsetDateTime lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }

    public boolean isOutdated() { return outdated; }
    public void setOutdated(boolean outdated) { this.outdated = outdated; }

    public List<String> getCommodities() { return commodities; }
    public void setCommodities(List<String> commodities) { this.commodities = commodities; }

    public String getApplicableSoilTypes() { return applicableSoilTypes; }
    public void setApplicableSoilTypes(String applicableSoilTypes) { this.applicableSoilTypes = applicableSoilTypes; }

    public String getApplicableSeasons() { return applicableSeasons; }
    public void setApplicableSeasons(String applicableSeasons) { this.applicableSeasons = applicableSeasons; }
}
