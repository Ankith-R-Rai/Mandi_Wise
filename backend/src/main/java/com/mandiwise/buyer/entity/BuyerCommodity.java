package com.mandiwise.buyer.entity;

import com.mandiwise.market.entity.Commodity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "buyer_commodities")
public class BuyerCommodity {

    @EmbeddedId
    private BuyerCommodityId id = new BuyerCommodityId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("buyerId")
    @JoinColumn(name = "buyer_id", nullable = false)
    private Buyer buyer;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("commodityId")
    @JoinColumn(name = "commodity_id", nullable = false)
    private Commodity commodity;

    @Column(name = "buying_capacity_kg", nullable = false)
    private int buyingCapacityKg = 1000;

    @Column(name = "quoted_price_per_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal quotedPricePerKg;

    @Column(name = "mandi_price_benchmark_per_kg", precision = 10, scale = 2)
    private BigDecimal mandiPriceBenchmarkPerKg;

    @Column(name = "retail_market_price_per_kg", precision = 10, scale = 2)
    private BigDecimal retailMarketPricePerKg;

    @Column(name = "min_grade_accepted", nullable = false, length = 20)
    private String minGradeAccepted = "Grade B";

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public BuyerCommodity() {}

    public BuyerCommodity(Buyer buyer, Commodity commodity, int buyingCapacityKg,
                          BigDecimal quotedPricePerKg, BigDecimal mandiPriceBenchmarkPerKg,
                          BigDecimal retailMarketPricePerKg, String minGradeAccepted) {
        this.buyer = buyer;
        this.commodity = commodity;
        this.id = new BuyerCommodityId(buyer.getId(), commodity.getId());
        this.buyingCapacityKg = buyingCapacityKg;
        this.quotedPricePerKg = quotedPricePerKg;
        this.mandiPriceBenchmarkPerKg = mandiPriceBenchmarkPerKg;
        this.retailMarketPricePerKg = retailMarketPricePerKg;
        this.minGradeAccepted = minGradeAccepted != null ? minGradeAccepted : "Grade B";
    }

    public BuyerCommodityId getId() {
        return id;
    }

    public void setId(BuyerCommodityId id) {
        this.id = id;
    }

    public Buyer getBuyer() {
        return buyer;
    }

    public void setBuyer(Buyer buyer) {
        this.buyer = buyer;
        if (buyer != null && buyer.getId() != null) {
            this.id.setBuyerId(buyer.getId());
        }
    }

    public Commodity getCommodity() {
        return commodity;
    }

    public void setCommodity(Commodity commodity) {
        this.commodity = commodity;
        if (commodity != null && commodity.getId() != null) {
            this.id.setCommodityId(commodity.getId());
        }
    }

    public int getBuyingCapacityKg() {
        return buyingCapacityKg;
    }

    public void setBuyingCapacityKg(int buyingCapacityKg) {
        this.buyingCapacityKg = buyingCapacityKg;
    }

    public BigDecimal getQuotedPricePerKg() {
        return quotedPricePerKg;
    }

    public void setQuotedPricePerKg(BigDecimal quotedPricePerKg) {
        this.quotedPricePerKg = quotedPricePerKg;
    }

    public BigDecimal getMandiPriceBenchmarkPerKg() {
        return mandiPriceBenchmarkPerKg;
    }

    public void setMandiPriceBenchmarkPerKg(BigDecimal mandiPriceBenchmarkPerKg) {
        this.mandiPriceBenchmarkPerKg = mandiPriceBenchmarkPerKg;
    }

    public BigDecimal getRetailMarketPricePerKg() {
        return retailMarketPricePerKg;
    }

    public void setRetailMarketPricePerKg(BigDecimal retailMarketPricePerKg) {
        this.retailMarketPricePerKg = retailMarketPricePerKg;
    }

    public String getMinGradeAccepted() {
        return minGradeAccepted;
    }

    public void setMinGradeAccepted(String minGradeAccepted) {
        this.minGradeAccepted = minGradeAccepted;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
