package com.mandiwise.insight.entity;

import com.mandiwise.market.entity.DataSource;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "agricultural_insights")
public class AgriculturalInsight {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(nullable = false, length = 220)
    private String title;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 100)
    private String district;

    @Column(name = "applicable_soil_types", nullable = false, length = 255)
    private String applicableSoilTypes = "ALL";

    @Column(name = "applicable_seasons", nullable = false, length = 120)
    private String applicableSeasons = "ALL";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id")
    private DataSource source;

    @Column(name = "source_label", nullable = false, length = 180)
    private String sourceLabel;

    @Column(name = "reliability_tier", nullable = false, length = 40)
    private String reliabilityTier = "OFFICIAL_EXTENSION";

    @Column(name = "last_verified_at", nullable = false)
    private OffsetDateTime lastVerifiedAt = OffsetDateTime.now();

    @Column(name = "publication_status", nullable = false, length = 30)
    private String publicationStatus = "PUBLISHED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @OneToMany(mappedBy = "insight", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<InsightCommodity> insightCommodities = new ArrayList<>();

    public AgriculturalInsight() {}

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

    public void addCommodityTag(InsightCommodity ic) {
        ic.setInsight(this);
        this.insightCommodities.add(ic);
    }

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

    public String getApplicableSoilTypes() { return applicableSoilTypes; }
    public void setApplicableSoilTypes(String applicableSoilTypes) { this.applicableSoilTypes = applicableSoilTypes; }

    public String getApplicableSeasons() { return applicableSeasons; }
    public void setApplicableSeasons(String applicableSeasons) { this.applicableSeasons = applicableSeasons; }

    public DataSource getSource() { return source; }
    public void setSource(DataSource source) { this.source = source; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public String getReliabilityTier() { return reliabilityTier; }
    public void setReliabilityTier(String reliabilityTier) { this.reliabilityTier = reliabilityTier; }

    public OffsetDateTime getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(OffsetDateTime lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }

    public String getPublicationStatus() { return publicationStatus; }
    public void setPublicationStatus(String publicationStatus) { this.publicationStatus = publicationStatus; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<InsightCommodity> getInsightCommodities() { return insightCommodities; }
    public void setInsightCommodities(List<InsightCommodity> insightCommodities) { this.insightCommodities = insightCommodities; }
}
