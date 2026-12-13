package com.mandiwise.dashboard.repository;

import com.mandiwise.dashboard.entity.QualityAssessmentLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QualityAssessmentLogRepository extends JpaRepository<QualityAssessmentLog, UUID> {
    List<QualityAssessmentLog> findTop5ByUserIdOrderByCreatedAtDesc(UUID userId);
}
