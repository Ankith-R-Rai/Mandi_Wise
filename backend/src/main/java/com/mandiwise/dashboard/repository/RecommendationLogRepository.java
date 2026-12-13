package com.mandiwise.dashboard.repository;

import com.mandiwise.dashboard.entity.RecommendationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecommendationLogRepository extends JpaRepository<RecommendationLog, UUID> {
    List<RecommendationLog> findTop5ByUserIdOrderByCreatedAtDesc(UUID userId);
}
