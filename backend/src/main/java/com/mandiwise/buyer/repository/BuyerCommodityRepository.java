package com.mandiwise.buyer.repository;

import com.mandiwise.buyer.entity.BuyerCommodity;
import com.mandiwise.buyer.entity.BuyerCommodityId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BuyerCommodityRepository extends JpaRepository<BuyerCommodity, BuyerCommodityId> {

    List<BuyerCommodity> findByIdBuyerId(UUID buyerId);

    List<BuyerCommodity> findByIdCommodityId(UUID commodityId);
}
