package com.mandiwise.dashboard.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class RecommendationLogDto {

    private UUID id;
    private String commodityName;
    private BigDecimal quantityKg;
    private String originDistrict;
    private String recommendedMarketName;
    private String recommendedMarketDistrict;
    private BigDecimal modalPricePerQuintal;
    private BigDecimal estimatedNetEarnings;
    private BigDecimal transportCost;
    private String vehicleType;
    private String grade;
    private Instant createdAt;

    public RecommendationLogDto() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getCommodityName() { return commodityName; }
    public void setCommodityName(String commodityName) { this.commodityName = commodityName; }

    public BigDecimal getQuantityKg() { return quantityKg; }
    public void setQuantityKg(BigDecimal quantityKg) { this.quantityKg = quantityKg; }

    public String getOriginDistrict() { return originDistrict; }
    public void setOriginDistrict(String originDistrict) { this.originDistrict = originDistrict; }

    public String getRecommendedMarketName() { return recommendedMarketName; }
    public void setRecommendedMarketName(String recommendedMarketName) { this.recommendedMarketName = recommendedMarketName; }

    public String getRecommendedMarketDistrict() { return recommendedMarketDistrict; }
    public void setRecommendedMarketDistrict(String recommendedMarketDistrict) { this.recommendedMarketDistrict = recommendedMarketDistrict; }

    public BigDecimal getModalPricePerQuintal() { return modalPricePerQuintal; }
    public void setModalPricePerQuintal(BigDecimal modalPricePerQuintal) { this.modalPricePerQuintal = modalPricePerQuintal; }

    public BigDecimal getEstimatedNetEarnings() { return estimatedNetEarnings; }
    public void setEstimatedNetEarnings(BigDecimal estimatedNetEarnings) { this.estimatedNetEarnings = estimatedNetEarnings; }

    public BigDecimal getTransportCost() { return transportCost; }
    public void setTransportCost(BigDecimal transportCost) { this.transportCost = transportCost; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
