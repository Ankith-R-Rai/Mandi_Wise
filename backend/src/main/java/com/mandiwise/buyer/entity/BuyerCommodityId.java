package com.mandiwise.buyer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class BuyerCommodityId implements Serializable {

    @Column(name = "buyer_id")
    private UUID buyerId;

    @Column(name = "commodity_id")
    private UUID commodityId;

    public BuyerCommodityId() {}

    public BuyerCommodityId(UUID buyerId, UUID commodityId) {
        this.buyerId = buyerId;
        this.commodityId = commodityId;
    }

    public UUID getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(UUID buyerId) {
        this.buyerId = buyerId;
    }

    public UUID getCommodityId() {
        return commodityId;
    }

    public void setCommodityId(UUID commodityId) {
        this.commodityId = commodityId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BuyerCommodityId that = (BuyerCommodityId) o;
        return Objects.equals(buyerId, that.buyerId) && Objects.equals(commodityId, that.commodityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buyerId, commodityId);
    }
}
