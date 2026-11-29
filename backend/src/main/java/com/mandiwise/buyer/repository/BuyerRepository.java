package com.mandiwise.buyer.repository;

import com.mandiwise.buyer.entity.Buyer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BuyerRepository extends JpaRepository<Buyer, UUID> {

    List<Buyer> findByIsActiveTrue();

    List<Buyer> findByDistrictIgnoreCaseAndIsActiveTrue(String district);

    List<Buyer> findByHighwayCorridorIgnoreCaseAndIsActiveTrue(String highwayCorridor);

    @Query("SELECT DISTINCT b.district FROM Buyer b WHERE b.isActive = true ORDER BY b.district ASC")
    List<String> findDistinctDistricts();

    @Query("SELECT DISTINCT b.highwayCorridor FROM Buyer b WHERE b.isActive = true AND b.highwayCorridor IS NOT NULL ORDER BY b.highwayCorridor ASC")
    List<String> findDistinctHighwayCorridors();

    @Query("SELECT DISTINCT b.buyerType FROM Buyer b WHERE b.isActive = true ORDER BY b.buyerType ASC")
    List<String> findDistinctBuyerTypes();

    @Query("SELECT DISTINCT b FROM Buyer b " +
           "LEFT JOIN b.buyerCommodities bc " +
           "LEFT JOIN bc.commodity c " +
           "WHERE b.isActive = true " +
           "AND (:district IS NULL OR LOWER(b.district) = LOWER(:district)) " +
           "AND (:buyerType IS NULL OR LOWER(b.buyerType) = LOWER(:buyerType)) " +
           "AND (:highwayCorridor IS NULL OR LOWER(b.highwayCorridor) = LOWER(:highwayCorridor)) " +
           "AND (:verifiedOnly = false OR b.verificationStatus = 'VERIFIED') " +
           "AND (:commodityName IS NULL OR LOWER(c.normalizedName) = LOWER(:commodityName) OR LOWER(c.name) = LOWER(:commodityName)) " +
           "AND (:searchQuery IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR LOWER(b.waypointLandmark) LIKE LOWER(CONCAT('%', :searchQuery, '%')))")
    Page<Buyer> findBuyersFiltered(
            @Param("district") String district,
            @Param("buyerType") String buyerType,
            @Param("highwayCorridor") String highwayCorridor,
            @Param("verifiedOnly") boolean verifiedOnly,
            @Param("commodityName") String commodityName,
            @Param("searchQuery") String searchQuery,
            Pageable pageable
    );

    @Query("SELECT DISTINCT b FROM Buyer b " +
           "LEFT JOIN FETCH b.buyerCommodities bc " +
           "LEFT JOIN FETCH bc.commodity c " +
           "WHERE b.isActive = true " +
           "AND LOWER(b.district) IN :districts")
    List<Buyer> findByDistrictsWithCommodities(@Param("districts") List<String> districts);
}
