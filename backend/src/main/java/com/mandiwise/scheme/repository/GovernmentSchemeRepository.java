package com.mandiwise.scheme.repository;

import com.mandiwise.scheme.entity.GovernmentScheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GovernmentSchemeRepository extends JpaRepository<GovernmentScheme, UUID> {

    Optional<GovernmentScheme> findBySlug(String slug);

    List<GovernmentScheme> findByIsActiveTrueOrderByNameAsc();

    @Query("SELECT DISTINCT s.level FROM GovernmentScheme s WHERE s.isActive = true ORDER BY s.level ASC")
    List<String> findDistinctLevels();

    @Query("SELECT DISTINCT s.category FROM GovernmentScheme s WHERE s.isActive = true ORDER BY s.category ASC")
    List<String> findDistinctCategories();
}
