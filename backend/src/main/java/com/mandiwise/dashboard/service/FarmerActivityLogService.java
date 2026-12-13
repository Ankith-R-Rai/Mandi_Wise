package com.mandiwise.dashboard.service;

import com.mandiwise.dashboard.entity.QualityAssessmentLog;
import com.mandiwise.dashboard.entity.RecommendationLog;
import com.mandiwise.dashboard.repository.QualityAssessmentLogRepository;
import com.mandiwise.dashboard.repository.RecommendationLogRepository;
import com.mandiwise.entity.User;
import com.mandiwise.quality.dto.QualityAnalysisResponseDto;
import com.mandiwise.recommendation.dto.MandiCandidateDto;
import com.mandiwise.recommendation.dto.RecommendationRequest;
import com.mandiwise.recommendation.dto.RecommendationResponse;
import com.mandiwise.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FarmerActivityLogService {

    private static final Logger log = LoggerFactory.getLogger(FarmerActivityLogService.class);

    private final RecommendationLogRepository recommendationLogRepository;
    private final QualityAssessmentLogRepository qualityAssessmentLogRepository;
    private final UserRepository userRepository;

    public FarmerActivityLogService(
            RecommendationLogRepository recommendationLogRepository,
            QualityAssessmentLogRepository qualityAssessmentLogRepository,
            UserRepository userRepository) {
        this.recommendationLogRepository = recommendationLogRepository;
        this.qualityAssessmentLogRepository = qualityAssessmentLogRepository;
        this.userRepository = userRepository;
    }

    public Optional<String> getAuthenticatedEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        String name = auth.getName();
        if (name == null || name.isBlank() || "anonymousUser".equalsIgnoreCase(name)) {
            return Optional.empty();
        }
        return Optional.of(name.trim().toLowerCase(Locale.ROOT));
    }

    @Transactional
    public void recordRecommendationForCurrentUser(RecommendationRequest request, RecommendationResponse response) {
        getAuthenticatedEmail().ifPresent(email -> recordRecommendation(email, request, response));
    }

    @Transactional
    public void recordRecommendation(String email, RecommendationRequest request, RecommendationResponse response) {
        if (email == null || email.isBlank() || "anonymousUser".equalsIgnoreCase(email)) return;
        if (response == null || response.getTopRecommendation() == null) return;

        try {
            Optional<User> userOpt = userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT));
            if (userOpt.isEmpty()) return;

            MandiCandidateDto top = response.getTopRecommendation();
            BigDecimal netEarnings = top.getBreakdown() != null && top.getBreakdown().getNetEarnings() != null
                    ? top.getBreakdown().getNetEarnings()
                    : BigDecimal.ZERO;
            BigDecimal transportCost = top.getBreakdown() != null && top.getBreakdown().getTransportCost() != null
                    ? top.getBreakdown().getTransportCost()
                    : BigDecimal.ZERO;

            RecommendationLog entry = new RecommendationLog();
            entry.setUser(userOpt.get());
            entry.setCommodityName(response.getCommodityName() != null ? response.getCommodityName() : "Unknown");
            entry.setQuantityKg(response.getQuantityKg() != null ? response.getQuantityKg() : BigDecimal.ONE);
            entry.setOriginDistrict(response.getOriginDistrict() != null ? response.getOriginDistrict() : "Karnataka");
            entry.setRecommendedMarketName(top.getMarketName() != null ? top.getMarketName() : "APMC Mandi");
            entry.setRecommendedMarketDistrict(top.getDistrict());
            entry.setModalPricePerQuintal(top.getModalPrice() != null ? top.getModalPrice() : BigDecimal.ZERO);
            entry.setEstimatedNetEarnings(netEarnings);
            entry.setTransportCost(transportCost);
            entry.setVehicleType(response.getVehicleType() != null ? response.getVehicleType().name() : null);
            entry.setGrade(request != null ? request.getGrade() : null);

            recommendationLogRepository.save(entry);
        } catch (Exception ex) {
            log.warn("Non-fatal failure recording recommendation activity for {}: {}", email, ex.getMessage());
        }
    }

    @Transactional
    public void recordQualityAssessmentForCurrentUser(QualityAnalysisResponseDto dto, String imageFilename) {
        getAuthenticatedEmail().ifPresent(email -> recordQualityAssessment(email, dto, imageFilename));
    }

    @Transactional
    public void recordQualityAssessment(String email, QualityAnalysisResponseDto dto, String imageFilename) {
        if (email == null || email.isBlank() || "anonymousUser".equalsIgnoreCase(email)) return;
        if (dto == null) return;

        try {
            Optional<User> userOpt = userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT));
            if (userOpt.isEmpty()) return;

            String vegetable = dto.getIdentification() != null && dto.getIdentification().getPredictedVegetable() != null
                    ? dto.getIdentification().getPredictedVegetable()
                    : "Produce";
            String grade = dto.getGrading() != null && dto.getGrading().getGrade() != null
                    ? dto.getGrading().getGrade()
                    : "Visual Estimate";
            String color = dto.getQuality() != null ? dto.getQuality().getFreshnessClassification() : null;

            Double rawConf = dto.getGrading() != null && dto.getGrading().getConfidence() != null
                    ? dto.getGrading().getConfidence()
                    : (dto.getIdentification() != null ? dto.getIdentification().getConfidence() : null);
            BigDecimal conf = rawConf != null
                    ? BigDecimal.valueOf(rawConf).setScale(2, RoundingMode.HALF_UP)
                    : null;

            List<QualityAnalysisResponseDto.DefectDto> defects = dto.getDefects();
            String defectSummary = (defects == null || defects.isEmpty())
                    ? "No visible defects reported"
                    : defects.stream()
                            .filter(d -> d != null && d.getDefectType() != null && !d.getDefectType().isBlank())
                            .map(d -> d.getSeverity() != null ? d.getDefectType() + " (" + d.getSeverity() + ")" : d.getDefectType())
                            .collect(Collectors.joining(", "));
            if (defectSummary.isBlank()) {
                defectSummary = "Inspected with minor/unspecified marks";
            }

            QualityAssessmentLog entry = new QualityAssessmentLog();
            entry.setUser(userOpt.get());
            entry.setVegetableType(vegetable);
            entry.setEstimatedGrade(grade);
            entry.setColorClassification(color);
            entry.setConfidenceScore(conf);
            entry.setDefectSummary(defectSummary);
            entry.setImageFilename(imageFilename);

            qualityAssessmentLogRepository.save(entry);
        } catch (Exception ex) {
            log.warn("Non-fatal failure recording quality scan activity for {}: {}", email, ex.getMessage());
        }
    }
}
