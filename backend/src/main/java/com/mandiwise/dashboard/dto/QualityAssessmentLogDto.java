package com.mandiwise.dashboard.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class QualityAssessmentLogDto {

    private UUID id;
    private String vegetableType;
    private String estimatedGrade;
    private String colorClassification;
    private BigDecimal confidenceScore;
    private String defectSummary;
    private String imageFilename;
    private Instant createdAt;

    public QualityAssessmentLogDto() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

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
