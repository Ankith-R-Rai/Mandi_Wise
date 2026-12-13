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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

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
    private final TransactionTemplate requiresNewTx;

    public FarmerActivityLogService(
            RecommendationLogRepository recommendationLogRepository,
            QualityAssessmentLogRepository qualityAssessmentLogRepository,
            UserRepository userRepository,
            PlatformTransactionManager transactionManager) {
        this.recommendationLogRepository = recommendationLogRepository;
        this.qualityAssessmentLogRepository = qualityAssessmentLogRepository;
        this.userRepository = userRepository;
        this.requiresNewTx = new TransactionTemplate(transactionManager);
        this.requiresNewTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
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

    public void recordRecommendationForCurrentUser(RecommendationRequest request, RecommendationResponse response) {
        getAuthenticatedEmail().ifPresent(email -> recordRecommendation(email, request, response));
    }

    public void recordRecommendation(String email, RecommendationRequest request, RecommendationResponse response) {
        if (email == null || email.isBlank() || "anonymousUser".equalsIgnoreCase(email)) return;
        if (response == null || response.getTopRecommendation() == null) return;

        try {
            requiresNewTx.executeWithoutResult(status -> {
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
                entry.setCommodityName(trimTo(response.getCommodityName(), 120, "Unknown"));
                entry.setQuantityKg(response.getQuantityKg() != null ? response.getQuantityKg() : BigDecimal.ONE);
                entry.setOriginDistrict(trimTo(response.getOriginDistrict(), 100, "Karnataka"));
                entry.setRecommendedMarketName(trimTo(top.getMarketName(), 180, "APMC Mandi"));
                entry.setRecommendedMarketDistrict(trimToNullable(top.getDistrict(), 100));
                entry.setModalPricePerQuintal(top.getModalPrice() != null ? top.getModalPrice() : BigDecimal.ZERO);
                entry.setEstimatedNetEarnings(netEarnings);
                entry.setTransportCost(transportCost);
                entry.setVehicleType(response.getVehicleType() != null ? trimToNullable(response.getVehicleType().name(), 60) : null);
                entry.setGrade(request != null ? trimToNullable(request.getGrade(), 60) : null);

                recommendationLogRepository.saveAndFlush(entry);
            });
        } catch (Exception ex) {
            log.warn("Non-fatal failure recording recommendation activity for {}: {}", email, ex.getMessage());
        }
    }

    public void recordQualityAssessmentForCurrentUser(QualityAnalysisResponseDto dto, String imageFilename) {
        getAuthenticatedEmail().ifPresent(email -> recordQualityAssessment(email, dto, imageFilename));
    }

    public void recordQualityAssessment(String email, QualityAnalysisResponseDto dto, String imageFilename) {
        if (email == null || email.isBlank() || "anonymousUser".equalsIgnoreCase(email)) return;
        if (dto == null) return;

        try {
            requiresNewTx.executeWithoutResult(status -> {
                Optional<User> userOpt = userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT));
                if (userOpt.isEmpty()) return;

                String vegetable = dto.getIdentification() != null
                        ? trimTo(dto.getIdentification().getPredictedVegetable(), 80, "Produce")
                        : "Produce";
                String grade = dto.getGrading() != null
                        ? trimTo(dto.getGrading().getGrade(), 80, "Visual Estimate")
                        : "Visual Estimate";
                String color = dto.getQuality() != null
                        ? trimToNullable(dto.getQuality().getFreshnessClassification(), 120)
                        : null;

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
                entry.setImageFilename(trimToNullable(imageFilename, 255));

                qualityAssessmentLogRepository.saveAndFlush(entry);
            });
        } catch (Exception ex) {
            log.warn("Non-fatal failure recording quality scan activity for {}: {}", email, ex.getMessage());
        }
    }

    private String trimTo(String val, int maxLen, String fallback) {
        if (val == null || val.isBlank()) return fallback;
        String trimmed = val.trim();
        return trimmed.length() <= maxLen ? trimmed : trimmed.substring(0, maxLen);
    }

    private String trimToNullable(String val, int maxLen) {
        if (val == null || val.isBlank()) return null;
        String trimmed = val.trim();
        return trimmed.length() <= maxLen ? trimmed : trimmed.substring(0, maxLen);
    }
}
