package com.mandiwise.insight.service;

import com.mandiwise.insight.dto.*;
import com.mandiwise.insight.entity.AgriculturalInsight;
import com.mandiwise.insight.entity.CropRotationRule;
import com.mandiwise.insight.entity.InsightCommodity;
import com.mandiwise.insight.repository.AgriculturalInsightRepository;
import com.mandiwise.insight.repository.CropRotationRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class InsightService {

    public static final String INSIGHT_DISCLAIMER =
            "Agricultural insights summarize ICAR, UAS Bengaluru, and public extension advisories. Verify local field conditions with your nearest Raitha Samparka Kendra (RSK) before chemical or varietal adoption.";

    public static final String ROTATION_DISCLAIMER =
            "Crop rotation guidance supports agronomic planning and is not a guaranteed yield or profit prediction. Final crop choice depends on local rainfall, soil test results, and water availability.";

    private static final int OUTDATED_DAYS = 365;

    private final AgriculturalInsightRepository insightRepository;
    private final CropRotationRuleRepository rotationRuleRepository;

    public InsightService(
            AgriculturalInsightRepository insightRepository,
            CropRotationRuleRepository rotationRuleRepository) {
        this.insightRepository = insightRepository;
        this.rotationRuleRepository = rotationRuleRepository;
    }

    public InsightsOverviewResponseDto getInsights(
            String commodity,
            String category,
            String district,
            String soilType,
            String season,
            String reliabilityTier,
            String search) {

        List<AgriculturalInsight> allInsights = insightRepository.findDistinctWithCommodities();
        List<AgriculturalInsightDto> filtered = new ArrayList<>();

        for (AgriculturalInsight insight : allInsights) {
            if (isNonBlank(category) && !category.trim().equalsIgnoreCase(insight.getCategory())) continue;
            if (isNonBlank(reliabilityTier) && !reliabilityTier.trim().equalsIgnoreCase(insight.getReliabilityTier())) continue;

            if (isNonBlank(commodity)) {
                String commNorm = commodity.trim().toLowerCase();
                boolean matchesComm = insight.getInsightCommodities().stream().anyMatch(ic ->
                        ic.getCommodityNormalizedName().equalsIgnoreCase(commNorm) ||
                        ic.getCommodityDisplayName().equalsIgnoreCase(commodity.trim()));
                if (!matchesComm) continue;
            }

            if (isNonBlank(district) && isNonBlank(insight.getDistrict())) {
                // Keep Karnataka-wide insights (district == null) plus matching district insights
                if (!insight.getDistrict().equalsIgnoreCase(district.trim())) continue;
            }

            if (isNonBlank(soilType) && !isWildcard(insight.getApplicableSoilTypes())) {
                if (!matchesTag(soilType, insight.getApplicableSoilTypes())) continue;
            }

            if (isNonBlank(season) && !isWildcard(insight.getApplicableSeasons())) {
                if (!matchesTag(season, insight.getApplicableSeasons())) continue;
            }

            if (isNonBlank(search)) {
                String q = search.trim().toLowerCase();
                boolean matchesSearch = insight.getTitle().toLowerCase().contains(q)
                        || insight.getSummary().toLowerCase().contains(q)
                        || insight.getContent().toLowerCase().contains(q)
                        || insight.getSourceLabel().toLowerCase().contains(q);
                if (!matchesSearch) continue;
            }

            filtered.add(mapToDto(insight, commodity, district, soilType, season));
        }

        // Prioritize context-matched and district-specific records first
        filtered.sort(Comparator
                .comparing(AgriculturalInsightDto::isPersonalizedMatch, Comparator.reverseOrder())
                .thenComparing(AgriculturalInsightDto::isDistrictSpecific, Comparator.reverseOrder()));

        InsightsOverviewResponseDto response = new InsightsOverviewResponseDto();
        response.setInsights(filtered);
        response.setAdvisoryDisclaimer(INSIGHT_DISCLAIMER);

        Map<String, String> activeCtx = new LinkedHashMap<>();
        List<String> missingNotices = new ArrayList<>();

        if (isNonBlank(district)) activeCtx.put("district", district.trim());
        else missingNotices.add("District not set — showing Karnataka-wide advisories alongside regional alerts.");

        if (isNonBlank(commodity)) activeCtx.put("commodity", commodity.trim());

        if (isNonBlank(soilType)) activeCtx.put("soilType", soilType.trim());
        else missingNotices.add("Soil type not specified — soil-specific nutrient or drainage caveats may apply.");

        if (isNonBlank(season)) activeCtx.put("season", season.trim());
        else missingNotices.add("Cropping season not selected — showing Kharif, Rabi, and Zaid guidance together.");

        response.setActiveContextUsed(activeCtx);
        response.setMissingContextNotices(missingNotices);
        return response;
    }

    public CropRotationResponseDto getCropRotationSuggestions(
            String previousCrop,
            String district,
            String soilType,
            String irrigationType,
            String season) {

        String cropInput = isNonBlank(previousCrop) ? previousCrop.trim() : "Tomato";
        String normalized = cropInput.toLowerCase();

        List<CropRotationRule> rules = rotationRuleRepository
                .findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc(normalized);

        CropRotationResponseDto response = new CropRotationResponseDto();
        response.setPreviousCrop(cropInput);
        response.setAdvisoryDisclaimer(ROTATION_DISCLAIMER);

        List<String> warnings = new ArrayList<>();
        if (!isNonBlank(soilType)) {
            warnings.add("Soil type not provided — confirm suitability for Red Loam vs. Black Cotton soil before sowing.");
        }
        if (!isNonBlank(irrigationType)) {
            warnings.add("Irrigation type not provided — water availability determines rainfed millet vs. drip legume selection.");
        }
        if (!isNonBlank(season)) {
            warnings.add("Season not provided — Kharif vs. Rabi timing alters pest pressure and curing windows.");
        }

        if (rules.isEmpty()) {
            response.setPreviousCropFamily("Unknown / Unsupported");
            warnings.add("No verified Karnataka crop rotation rule found for '" + cropInput
                    + "'. Supported crops: Tomato, Onion, Potato, Green Chilli, and Brinjal. Consult your nearest Raitha Samparka Kendra.");
            response.setMissingContextWarnings(warnings);
            return response;
        }

        response.setPreviousCropFamily(rules.get(0).getPreviousCropFamily());
        response.setMissingContextWarnings(warnings);

        List<CropRotationSuggestionDto> suggestions = rules.stream()
                .map(rule -> scoreRule(rule, district, soilType, irrigationType, season))
                .sorted(Comparator.comparingInt(CropRotationSuggestionDto::getSuitabilityScore).reversed())
                .collect(Collectors.toList());

        response.setSuggestions(suggestions);
        return response;
    }

    private AgriculturalInsightDto mapToDto(
            AgriculturalInsight insight,
            String commodity,
            String district,
            String soilType,
            String season) {

        AgriculturalInsightDto dto = new AgriculturalInsightDto();
        dto.setId(insight.getId());
        dto.setSlug(insight.getSlug());
        dto.setTitle(insight.getTitle());
        dto.setCategory(insight.getCategory());
        dto.setSummary(insight.getSummary());
        dto.setContent(insight.getContent());
        dto.setDistrict(insight.getDistrict());
        dto.setDistrictSpecific(isNonBlank(insight.getDistrict()));
        dto.setReliabilityTier(insight.getReliabilityTier());
        dto.setPublicationStatus(insight.getPublicationStatus());
        dto.setSourceLabel(insight.getSourceLabel());
        dto.setSourceUrl(insight.getSource() != null ? insight.getSource().getBaseUrl() : null);
        dto.setLastVerifiedAt(insight.getLastVerifiedAt());
        dto.setApplicableSoilTypes(insight.getApplicableSoilTypes());
        dto.setApplicableSeasons(insight.getApplicableSeasons());

        boolean outdated = !"PUBLISHED".equalsIgnoreCase(insight.getPublicationStatus())
                || (insight.getLastVerifiedAt() != null && insight.getLastVerifiedAt().isBefore(OffsetDateTime.now().minusDays(OUTDATED_DAYS)));
        dto.setOutdated(outdated);

        dto.setCommodities(insight.getInsightCommodities().stream()
                .map(InsightCommodity::getCommodityDisplayName)
                .collect(Collectors.toList()));

        boolean matchedDistrict = isNonBlank(district) && isNonBlank(insight.getDistrict())
                && district.trim().equalsIgnoreCase(insight.getDistrict());
        boolean matchedSoil = isNonBlank(soilType) && !isWildcard(insight.getApplicableSoilTypes())
                && matchesTag(soilType, insight.getApplicableSoilTypes());
        boolean matchedSeason = isNonBlank(season) && !isWildcard(insight.getApplicableSeasons())
                && matchesTag(season, insight.getApplicableSeasons());
        boolean matchedCrop = isNonBlank(commodity) && insight.getInsightCommodities().stream()
                .anyMatch(ic -> ic.getCommodityNormalizedName().equalsIgnoreCase(commodity.trim()));

        dto.setPersonalizedMatch(matchedDistrict || matchedSoil || matchedSeason || matchedCrop);
        return dto;
    }

    private CropRotationSuggestionDto scoreRule(
            CropRotationRule rule,
            String district,
            String soilType,
            String irrigationType,
            String season) {

        int score = Math.max(10, 50 - (rule.getPriorityRank() * 5));
        List<String> matched = new ArrayList<>();

        if (isNonBlank(soilType)) {
            if (isWildcard(rule.getSuitableSoilTypes()) || matchesTag(soilType, rule.getSuitableSoilTypes())) {
                score += 20;
                matched.add("Soil: " + soilType.replace('_', ' '));
            } else {
                score -= 15;
            }
        }
        if (isNonBlank(season)) {
            if (isWildcard(rule.getSuitableSeasons()) || matchesTag(season, rule.getSuitableSeasons())) {
                score += 20;
                matched.add("Season: " + season.replace('_', ' '));
            } else {
                score -= 15;
            }
        }
        if (isNonBlank(irrigationType)) {
            if (isWildcard(rule.getSuitableIrrigationTypes()) || matchesTag(irrigationType, rule.getSuitableIrrigationTypes())) {
                score += 15;
                matched.add("Irrigation: " + irrigationType.replace('_', ' '));
            } else {
                score -= 10;
            }
        }
        if (isNonBlank(district)) {
            matched.add("Region: " + district + " (Karnataka)");
        }

        CropRotationSuggestionDto dto = new CropRotationSuggestionDto();
        dto.setSlug(rule.getSlug());
        dto.setRecommendedNextCrop(rule.getRecommendedNextCrop());
        dto.setRecommendedFamily(rule.getRecommendedFamily());
        dto.setSuitabilityScore(Math.max(10, Math.min(100, score)));
        dto.setMatchedConditions(matched);
        dto.setAgronomicRationale(rule.getAgronomicRationale());
        dto.setSoilBenefitSummary(rule.getSoilBenefitSummary());
        dto.setCautionsAndLimitations(rule.getCautionsAndLimitations());
        dto.setSourceLabel(rule.getSourceLabel());
        dto.setLastVerifiedAt(rule.getLastVerifiedAt());
        return dto;
    }

    private boolean isWildcard(String value) {
        return value == null || value.isBlank() || "ALL".equalsIgnoreCase(value.trim());
    }

    private boolean matchesTag(String candidate, String csvTargets) {
        String norm = candidate.trim().toLowerCase();
        for (String token : csvTargets.split(",")) {
            if (token.trim().toLowerCase().equals(norm)) return true;
        }
        return false;
    }

    private boolean isNonBlank(String val) {
        return val != null && !val.isBlank();
    }
}
