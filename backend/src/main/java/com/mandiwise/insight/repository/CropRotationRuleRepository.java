package com.mandiwise.insight.repository;

import com.mandiwise.insight.entity.CropRotationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CropRotationRuleRepository extends JpaRepository<CropRotationRule, UUID> {

    Optional<CropRotationRule> findBySlug(String slug);

    List<CropRotationRule> findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc(String previousCropNormalized);
}
