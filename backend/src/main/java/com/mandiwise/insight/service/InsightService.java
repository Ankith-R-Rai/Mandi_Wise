package com.mandiwise.insight.service;

import com.mandiwise.insight.dto.*;
import com.mandiwise.insight.entity.AgriculturalInsight;
import com.mandiwise.insight.entity.CropRotationRule;
import com.mandiwise.insight.entity.InsightCommodity;
import com.mandiwise.insight.repository.AgriculturalInsightRepository;
import com.mandiwise.insight.repository.CropRotationRuleRepository;
import com.mandiwise.market.entity.MarketPrice;
import com.mandiwise.market.repository.MarketPriceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class InsightService {

    public static final String INSIGHT_DISCLAIMER =
            "Agricultural insights summarize ICAR, UAS Bengaluru, and public extension advisories. Verify local field conditions with your nearest Raitha Samparka Kendra (RSK) before chemical or varietal adoption.";

    public static final String ROTATION_DISCLAIMER =
            "Next-crop recommendations combine agronomic rotation breaks, 14-day Open-Meteo/IMD weather outlooks, and historical MSP/AGMARKNET/DES benchmarks. Each figure is an indicative range and is not a guaranteed yield or profit prediction.";

    private static final int OUTDATED_DAYS = 365;

    private final AgriculturalInsightRepository insightRepository;
    private final CropRotationRuleRepository rotationRuleRepository;
    private final WeatherForecastService weatherForecastService;
    private final MarketPriceRepository marketPriceRepository;

    public InsightService(
            AgriculturalInsightRepository insightRepository,
            CropRotationRuleRepository rotationRuleRepository,
            WeatherForecastService weatherForecastService,
            MarketPriceRepository marketPriceRepository) {
        this.insightRepository = insightRepository;
        this.rotationRuleRepository = rotationRuleRepository;
        this.weatherForecastService = weatherForecastService;
        this.marketPriceRepository = marketPriceRepository;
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
        return getCropRotationSuggestions(previousCrop, district, soilType, irrigationType, season, null, "COMPOSITE");
    }

    public CropRotationResponseDto getCropRotationSuggestions(
            String previousCrop,
            String district,
            String soilType,
            String irrigationType,
            String season,
            BigDecimal landAreaAcres,
            String sortBy) {

        String cropInput = isNonBlank(previousCrop) ? previousCrop.trim() : "Tomato";
        String normalized = cropInput.toLowerCase();
        String effectiveSort = normalizeSortBy(sortBy);
        BigDecimal positiveAcres = (landAreaAcres != null && landAreaAcres.compareTo(BigDecimal.ZERO) > 0)
                ? landAreaAcres.setScale(2, RoundingMode.HALF_UP)
                : null;

        List<CropRotationRule> rules = rotationRuleRepository
                .findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc(normalized);

        DistrictWeatherSnapshotDto weather = weatherForecastService.get14DayOutlook(district, season);

        CropRotationResponseDto response = new CropRotationResponseDto();
        response.setPreviousCrop(cropInput);
        response.setSortBy(effectiveSort);
        response.setLandAreaAcres(positiveAcres);
        response.setWeatherSnapshot(weather);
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
        if (!weather.isLiveForecast()) {
            warnings.add("Live 14-day district forecast unavailable — using " + weather.getSourceLabel() + ".");
        }

        if (rules.isEmpty()) {
            response.setPreviousCropFamily("Unknown / Unsupported");
            warnings.add("No verified Karnataka crop rotation rule found for '" + cropInput
                    + "'. Supported crops: Tomato, Onion, Potato, Green Chilli, Brinjal, Ragi, and Maize. Consult your nearest Raitha Samparka Kendra.");
            response.setMissingContextWarnings(warnings);
            return response;
        }

        response.setPreviousCropFamily(rules.get(0).getPreviousCropFamily());
        response.setMissingContextWarnings(warnings);

        List<ScoredCandidate> candidates = rules.stream()
                .map(rule -> evaluateCandidate(rule, district, soilType, irrigationType, season, positiveAcres, weather))
                .collect(Collectors.toList());

        normalizeProfitAndCompositeScores(candidates);

        Comparator<ScoredCandidate> comparator = switch (effectiveSort) {
            case "PROFIT" -> Comparator
                    .comparing((ScoredCandidate c) -> c.netMidPerAcre)
                    .reversed()
                    .thenComparing(Comparator.comparingInt((ScoredCandidate c) -> c.dto.getCompositeScore()).reversed());
            case "WEATHER_AND_FARM" -> Comparator
                    .comparingInt((ScoredCandidate c) -> c.dto.getAgronomyScore() + c.dto.getWeatherScore())
                    .reversed()
                    .thenComparing(Comparator.comparingInt((ScoredCandidate c) -> c.dto.getCompositeScore()).reversed());
            default -> Comparator
                    .comparingInt((ScoredCandidate c) -> c.dto.getCompositeScore())
                    .reversed()
                    .thenComparing(Comparator.comparing((ScoredCandidate c) -> c.netMidPerAcre).reversed());
        };

        response.setSuggestions(candidates.stream()
                .sorted(comparator)
                .map(c -> c.dto)
                .collect(Collectors.toList()));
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

    private ScoredCandidate evaluateCandidate(
            CropRotationRule rule,
            String district,
            String soilType,
            String irrigationType,
            String season,
            BigDecimal landAreaAcres,
            DistrictWeatherSnapshotDto weather) {

        int agronomyScore = Math.max(10, 22 - Math.max(0, rule.getPriorityRank() - 1) * 4);
        List<String> matched = new ArrayList<>();

        if (isNonBlank(soilType)) {
            if (isWildcard(rule.getSuitableSoilTypes()) || matchesTag(soilType, rule.getSuitableSoilTypes())) {
                agronomyScore += 8;
                matched.add("Soil: " + soilType.replace('_', ' '));
            } else {
                agronomyScore -= 8;
            }
        }
        if (isNonBlank(season)) {
            if (isWildcard(rule.getSuitableSeasons()) || matchesTag(season, rule.getSuitableSeasons())) {
                agronomyScore += 6;
                matched.add("Season: " + season.replace('_', ' '));
            } else {
                agronomyScore -= 6;
            }
        }
        if (isNonBlank(irrigationType)) {
            if (isWildcard(rule.getSuitableIrrigationTypes()) || matchesTag(irrigationType, rule.getSuitableIrrigationTypes())) {
                agronomyScore += 4;
                matched.add("Irrigation: " + irrigationType.replace('_', ' '));
            } else {
                agronomyScore -= 4;
            }
        }
        if (isNonBlank(district)) {
            matched.add("Region: " + district + " (Karnataka)");
        }
        agronomyScore = Math.max(0, Math.min(40, agronomyScore));

        WeatherEval weatherEval = evaluateWeatherFit(rule, weather);

        ResolvedPrice resolvedPrice = resolvePricePerQuintal(rule, district);
        BigDecimal yieldMin = rule.getExpectedYieldMinQAcre() != null ? rule.getExpectedYieldMinQAcre() : BigDecimal.ZERO;
        BigDecimal yieldMax = rule.getExpectedYieldMaxQAcre() != null ? rule.getExpectedYieldMaxQAcre() : BigDecimal.ZERO;
        BigDecimal cost = rule.getEstimatedCostPerAcre() != null ? rule.getEstimatedCostPerAcre() : BigDecimal.ZERO;

        BigDecimal netMin = resolvedPrice.price.multiply(yieldMin).subtract(cost).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netMax = resolvedPrice.price.multiply(yieldMax).subtract(cost).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netMid = netMin.add(netMax).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

        CropRotationSuggestionDto dto = new CropRotationSuggestionDto();
        dto.setSlug(rule.getSlug());
        dto.setRecommendedNextCrop(rule.getRecommendedNextCrop());
        dto.setRecommendedFamily(rule.getRecommendedFamily());
        dto.setAgronomyScore(agronomyScore);
        dto.setWeatherScore(weatherEval.score);
        dto.setWeatherFitSummary(weatherEval.summary);
        dto.setPriceBasisType(resolvedPrice.basisType);
        dto.setPriceBasisLabel(resolvedPrice.basisLabel);
        dto.setEstimatedPricePerQuintal(resolvedPrice.price);
        dto.setExpectedYieldMinQAcre(yieldMin);
        dto.setExpectedYieldMaxQAcre(yieldMax);
        dto.setEstimatedCostPerAcre(cost);
        dto.setEstimatedNetMinPerAcre(netMin);
        dto.setEstimatedNetMaxPerAcre(netMax);
        if (landAreaAcres != null) {
            dto.setEstimatedTotalNetMinForFarm(netMin.multiply(landAreaAcres).setScale(2, RoundingMode.HALF_UP));
            dto.setEstimatedTotalNetMaxForFarm(netMax.multiply(landAreaAcres).setScale(2, RoundingMode.HALF_UP));
        }
        dto.setEconomicSourceLabel(rule.getEconomicSourceLabel() != null ? rule.getEconomicSourceLabel() : rule.getSourceLabel());
        dto.setMatchedConditions(matched);
        dto.setAgronomicRationale(rule.getAgronomicRationale());
        dto.setSoilBenefitSummary(rule.getSoilBenefitSummary());
        dto.setCautionsAndLimitations(rule.getCautionsAndLimitations());
        dto.setSourceLabel(rule.getSourceLabel());
        dto.setLastVerifiedAt(rule.getLastVerifiedAt());

        return new ScoredCandidate(dto, netMid);
    }

    private void normalizeProfitAndCompositeScores(List<ScoredCandidate> candidates) {
        if (candidates.isEmpty()) return;

        BigDecimal minMid = candidates.stream().map(c -> c.netMidPerAcre).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal maxMid = candidates.stream().map(c -> c.netMidPerAcre).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal spread = maxMid.subtract(minMid);

        for (ScoredCandidate c : candidates) {
            int profitScore;
            if (spread.compareTo(BigDecimal.ZERO) <= 0) {
                profitScore = c.netMidPerAcre.compareTo(BigDecimal.ZERO) > 0 ? 22 : 12;
            } else {
                double ratio = c.netMidPerAcre.subtract(minMid).doubleValue() / spread.doubleValue();
                profitScore = (int) Math.round(10 + (ratio * 20));
            }
            profitScore = Math.max(0, Math.min(30, profitScore));
            int composite = Math.max(1, Math.min(100, c.dto.getAgronomyScore() + c.dto.getWeatherScore() + profitScore));
            c.dto.setProfitScore(profitScore);
            c.dto.setCompositeScore(composite);
            c.dto.setSuitabilityScore(composite);
        }
    }

    private WeatherEval evaluateWeatherFit(CropRotationRule rule, DistrictWeatherSnapshotDto weather) {
        if (rule.getIdealTempMinC() == null || rule.getIdealTempMaxC() == null) {
            return new WeatherEval(20, "General Karnataka climate compatibility.");
        }

        double midTemp = (weather.getAvgTempMinC() + weather.getAvgTempMaxC()) / 2.0;
        double minT = rule.getIdealTempMinC().doubleValue();
        double maxT = rule.getIdealTempMaxC().doubleValue();

        double tempPenalty = 0.0;
        if (midTemp < minT) tempPenalty = (minT - midTemp) * 3.0;
        else if (midTemp > maxT) tempPenalty = (midTemp - maxT) * 3.0;
        int tempScore = (int) Math.max(0, Math.round(16 - tempPenalty));

        double rain = weather.getTotalRain14dMm();
        double minR = rule.getIdealRain14dMinMm() != null ? rule.getIdealRain14dMinMm().doubleValue() : 0.0;
        double maxR = rule.getIdealRain14dMaxMm() != null ? rule.getIdealRain14dMaxMm().doubleValue() : 150.0;

        double rainPenalty = 0.0;
        if (rain < minR) rainPenalty = (minR - rain) * 0.35;
        else if (rain > maxR) rainPenalty = (rain - maxR) * 0.25;
        int rainScore = (int) Math.max(0, Math.round(14 - rainPenalty));

        int totalWeatherScore = Math.max(0, Math.min(30, tempScore + rainScore));
        String summary;
        if (tempPenalty == 0 && rainPenalty == 0) {
            summary = String.format("Favorable 14-day window (%.1f-%.1f C, %.0f mm rain).",
                    weather.getAvgTempMinC(), weather.getAvgTempMaxC(), rain);
        } else if (rain < minR) {
            summary = String.format("Low 14-day rain (%.0f mm vs %.0f+ mm ideal); supplemental irrigation advised.", rain, minR);
        } else if (rain > maxR) {
            summary = String.format("High 14-day rain (%.0f mm vs %.0f mm max); ensure raised beds/drainage.", rain, maxR);
        } else {
            summary = String.format("Moderate temp variance (avg %.1f C vs %.0f-%.0f C ideal).", midTemp, minT, maxT);
        }

        return new WeatherEval(totalWeatherScore, summary);
    }

    private ResolvedPrice resolvePricePerQuintal(CropRotationRule rule, String district) {
        String basis = rule.getPriceBasisType() != null ? rule.getPriceBasisType() : "MARKET_LINKED_ESTIMATE";
        BigDecimal fallbackRef = rule.getReferencePricePerQuintal() != null
                ? rule.getReferencePricePerQuintal().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        if ("AGMARKNET_LIVE".equalsIgnoreCase(basis) && isNonBlank(rule.getTrackedCommodityName())) {
            List<MarketPrice> latest = marketPriceRepository.findLatestPricesByCommodityName(rule.getTrackedCommodityName());
            if (latest != null && !latest.isEmpty()) {
                Optional<MarketPrice> districtMatch = isNonBlank(district)
                        ? latest.stream().filter(mp -> mp.getMarket() != null && district.trim().equalsIgnoreCase(mp.getMarket().getDistrict())).findFirst()
                        : Optional.empty();
                MarketPrice chosen = districtMatch.orElse(latest.get(0));
                String marketTag = chosen.getMarket() != null ? chosen.getMarket().getName() : "Karnataka APMC";
                return new ResolvedPrice("AGMARKNET_LIVE", "AGMARKNET Live (" + marketTag + ")", chosen.getModalPrice().setScale(2, RoundingMode.HALF_UP));
            }
            return new ResolvedPrice("AGMARKNET_LIVE", "APMC Reference Benchmark", fallbackRef);
        }

        if ("GOVT_MSP".equalsIgnoreCase(basis)) {
            return new ResolvedPrice("GOVT_MSP", "GoI MSP (2025-26)", fallbackRef);
        }

        return new ResolvedPrice("MARKET_LINKED_ESTIMATE", "Market-Linked (No GoI MSP)", fallbackRef);
    }

    private String normalizeSortBy(String sortBy) {
        if (!isNonBlank(sortBy)) return "COMPOSITE";
        String upper = sortBy.trim().toUpperCase(Locale.ROOT);
        if ("PROFIT".equals(upper) || "WEATHER_AND_FARM".equals(upper)) {
            return upper;
        }
        return "COMPOSITE";
    }

    private static class ScoredCandidate {
        final CropRotationSuggestionDto dto;
        final BigDecimal netMidPerAcre;

        ScoredCandidate(CropRotationSuggestionDto dto, BigDecimal netMidPerAcre) {
            this.dto = dto;
            this.netMidPerAcre = netMidPerAcre;
        }
    }

    private record WeatherEval(int score, String summary) {}

    private record ResolvedPrice(String basisType, String basisLabel, BigDecimal price) {}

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
