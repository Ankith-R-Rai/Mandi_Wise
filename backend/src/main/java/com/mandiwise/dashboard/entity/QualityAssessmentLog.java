package com.mandiwise.dashboard.entity;

import com.mandiwise.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "quality_assessment_logs")
public class QualityAssessmentLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "vegetable_type", nullable = false, length = 80)
    private String vegetableType;

    @Column(name = "estimated_grade", nullable = false, length = 80)
    private String estimatedGrade;

    @Column(name = "color_classification", length = 120)
    private String colorClassification;

    @Column(name = "confidence_score", precision = 5, scale = 2)
    private BigDecimal confidenceScore;

    @Column(name = "defect_summary", columnDefinition = "TEXT")
    private String defectSummary;

    @Column(name = "image_filename", length = 255)
    private String imageFilename;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public QualityAssessmentLog() {}

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getVegetableType() { return vegetableType; }
    public void setVegetableType(String vegetableType) { this.vegetableType = vegetableType; }

    public String getEstimatedGrade() { return estimatedGrade; }
    public void setEstimatedGrade(String estimatedGrade) { this.estimatedGrade = estimatedGrade; }

    public String getColorClassification() { return colorClassification; }
    public void setColorClassification(String colorClassification) { this.colorClassification = colorClassification; }

    public BigDecimal getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(BigDecimal confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getDefectSummary() { return defectSummary; }
    public void setDefectSummary(String defectSummary) { this.defectSummary = defectSummary; }

    public String getImageFilename() { return imageFilename; }
    public void setImageFilename(String imageFilename) { this.imageFilename = imageFilename; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
