package com.mandiwise.insight.repository;

import com.mandiwise.insight.entity.AgriculturalInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AgriculturalInsightRepository extends JpaRepository<AgriculturalInsight, UUID> {

    Optional<AgriculturalInsight> findBySlug(String slug);

    @Query("SELECT DISTINCT i FROM AgriculturalInsight i " +
           "LEFT JOIN FETCH i.insightCommodities ic " +
           "LEFT JOIN FETCH ic.commodity " +
           "LEFT JOIN FETCH i.source " +
           "ORDER BY i.lastVerifiedAt DESC")
    List<AgriculturalInsight> findDistinctWithCommodities();
}
