package com.mandiwise.insight.entity;

import com.mandiwise.market.entity.Commodity;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
    name = "insight_commodities",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_insight_commodity_name", columnNames = {"insight_id", "commodity_normalized_name"})
    }
)
public class InsightCommodity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "insight_id", nullable = false)
    private AgriculturalInsight insight;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commodity_id")
    private Commodity commodity;

    @Column(name = "commodity_normalized_name", nullable = false, length = 120)
    private String commodityNormalizedName;

    @Column(name = "commodity_display_name", nullable = false, length = 120)
    private String commodityDisplayName;

    public InsightCommodity() {}

    public InsightCommodity(Commodity commodity, String commodityNormalizedName, String commodityDisplayName) {
        this.commodity = commodity;
        this.commodityNormalizedName = commodityNormalizedName;
        this.commodityDisplayName = commodityDisplayName;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public AgriculturalInsight getInsight() { return insight; }
    public void setInsight(AgriculturalInsight insight) { this.insight = insight; }

    public Commodity getCommodity() { return commodity; }
    public void setCommodity(Commodity commodity) { this.commodity = commodity; }

    public String getCommodityNormalizedName() { return commodityNormalizedName; }
    public void setCommodityNormalizedName(String commodityNormalizedName) { this.commodityNormalizedName = commodityNormalizedName; }

    public String getCommodityDisplayName() { return commodityDisplayName; }
    public void setCommodityDisplayName(String commodityDisplayName) { this.commodityDisplayName = commodityDisplayName; }
}
