package com.mandiwise.dashboard.entity;

import com.mandiwise.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "recommendation_logs")
public class RecommendationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "commodity_name", nullable = false, length = 120)
    private String commodityName;

    @Column(name = "quantity_kg", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantityKg;

    @Column(name = "origin_district", nullable = false, length = 100)
    private String originDistrict;

    @Column(name = "recommended_market_name", nullable = false, length = 180)
    private String recommendedMarketName;

    @Column(name = "recommended_market_district", length = 100)
    private String recommendedMarketDistrict;

    @Column(name = "modal_price_per_quintal", nullable = false, precision = 12, scale = 2)
    private BigDecimal modalPricePerQuintal;

    @Column(name = "estimated_net_earnings", nullable = false, precision = 14, scale = 2)
    private BigDecimal estimatedNetEarnings;

    @Column(name = "transport_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal transportCost;

    @Column(name = "vehicle_type", length = 60)
    private String vehicleType;

    @Column(length = 60)
    private String grade;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public RecommendationLog() {}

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
