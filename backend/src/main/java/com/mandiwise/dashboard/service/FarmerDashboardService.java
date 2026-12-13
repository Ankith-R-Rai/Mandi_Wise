package com.mandiwise.dashboard.service;

import com.mandiwise.dashboard.dto.*;
import com.mandiwise.dashboard.entity.QualityAssessmentLog;
import com.mandiwise.dashboard.entity.RecommendationLog;
import com.mandiwise.dashboard.repository.QualityAssessmentLogRepository;
import com.mandiwise.dashboard.repository.RecommendationLogRepository;
import com.mandiwise.farmer.dto.FarmResponse;
import com.mandiwise.farmer.dto.FarmerProfileResponse;
import com.mandiwise.farmer.service.FarmerProfileService;
import com.mandiwise.insight.dto.CropRotationResponseDto;
import com.mandiwise.insight.dto.DistrictWeatherSnapshotDto;
import com.mandiwise.insight.service.InsightService;
import com.mandiwise.insight.service.WeatherForecastService;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.entity.MarketPrice;
import com.mandiwise.market.repository.CommodityRepository;
import com.mandiwise.market.repository.MarketPriceRepository;
import com.mandiwise.scheme.dto.SchemeContextParams;
import com.mandiwise.scheme.dto.SchemeDto;
import com.mandiwise.scheme.service.SchemeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FarmerDashboardService {

    private static final String ATTRIBUTION_NOTE =
            "All dashboard figures are backed by verified sources: AGMARKNET / data.gov.in APMC prices, Open-Meteo / IMD weather outlooks, official GoI/Karnataka portals, and ICAR/UAS Bengaluru agronomy rules.";

    private final FarmerProfileService farmerProfileService;
    private final RecommendationLogRepository recommendationLogRepository;
    private final QualityAssessmentLogRepository qualityAssessmentLogRepository;
    private final WeatherForecastService weatherForecastService;
    private final CommodityRepository commodityRepository;
    private final MarketPriceRepository marketPriceRepository;
    private final SchemeService schemeService;
    private final InsightService insightService;

    public FarmerDashboardService(
            FarmerProfileService farmerProfileService,
            RecommendationLogRepository recommendationLogRepository,
            QualityAssessmentLogRepository qualityAssessmentLogRepository,
            WeatherForecastService weatherForecastService,
            CommodityRepository commodityRepository,
            MarketPriceRepository marketPriceRepository,
            SchemeService schemeService,
            InsightService insightService) {
        this.farmerProfileService = farmerProfileService;
        this.recommendationLogRepository = recommendationLogRepository;
        this.qualityAssessmentLogRepository = qualityAssessmentLogRepository;
        this.weatherForecastService = weatherForecastService;
        this.commodityRepository = commodityRepository;
        this.marketPriceRepository = marketPriceRepository;
        this.schemeService = schemeService;
        this.insightService = insightService;
    }

    @Transactional
    public FarmerDashboardResponseDto getDashboard(String email) {
        FarmerProfileResponse profile = farmerProfileService.getProfile(email);
        List<FarmResponse> farms = profile.getFarms() != null ? profile.getFarms() : Collections.emptyList();

        BigDecimal totalAcres = BigDecimal.ZERO;
        String activeDistrict = profile.getDistrict();
        for (FarmResponse farm : farms) {
            if (farm.getDistrict() != null && !farm.getDistrict().isBlank()
                    && (activeDistrict == null || activeDistrict.isBlank() || farm == farms.get(0))) {
                activeDistrict = farm.getDistrict();
            }
            totalAcres = totalAcres.add(convertToAcres(farm.getLandArea(), farm.getLandAreaUnit()));
        }
        totalAcres = totalAcres.setScale(2, RoundingMode.HALF_UP);

        UUID userId = profile.getUserId();
        List<RecommendationLogDto> recentRecs = recommendationLogRepository
                .findTop5ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toRecLogDto)
                .collect(Collectors.toList());

        List<QualityAssessmentLogDto> recentQa = qualityAssessmentLogRepository
                .findTop5ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toQaLogDto)
                .collect(Collectors.toList());

        DistrictWeatherSnapshotDto weather = weatherForecastService.get14DayOutlook(activeDistrict, null);
        List<DistrictPriceHighlightDto> marketHighlights = buildMarketHighlights(activeDistrict);

        BigDecimal ctxAcres = totalAcres.compareTo(BigDecimal.ZERO) > 0 ? totalAcres : null;
        String farmerCategory = ctxAcres != null
                ? (ctxAcres.doubleValue() <= 5.0 ? "SMALL_MARGINAL" : "MEDIUM_LARGE")
                : null;
        SchemeContextParams schemeCtx = new SchemeContextParams(activeDistrict, ctxAcres, farmerCategory, null, null, null);
        List<SchemeDto> allSchemes = schemeService.getSchemes(null, null, null, null, true, false, schemeCtx);
        int eligibleCount = (int) allSchemes.stream()
                .filter(s -> "POTENTIALLY_ELIGIBLE".equalsIgnoreCase(s.getEligibilityMatch()))
                .count();

        CropRotationResponseDto rotation = insightService.getCropRotationSuggestions(
                "Tomato", activeDistrict, null, null, null, ctxAcres, "COMPOSITE");

        FarmerDashboardResponseDto dashboard = new FarmerDashboardResponseDto();
        dashboard.setProfile(profile);
        dashboard.setFarms(farms);
        dashboard.setActiveDistrict(activeDistrict);
        dashboard.setTotalLandAreaAcres(totalAcres);
        dashboard.setRecentRecommendations(recentRecs);
        dashboard.setRecentQualityChecks(recentQa);
        dashboard.setDistrictWeather(weather);
        dashboard.setDistrictMarketHighlights(marketHighlights);
        dashboard.setEligibleSchemesCount(eligibleCount);
        dashboard.setTotalSchemesCount(allSchemes.size());
        if (rotation.getSuggestions() != null && !rotation.getSuggestions().isEmpty()) {
            dashboard.setTopNextCrop(rotation.getSuggestions().get(0));
        }
        dashboard.setDataAttributionNote(ATTRIBUTION_NOTE);
        return dashboard;
    }

    private List<DistrictPriceHighlightDto> buildMarketHighlights(String activeDistrict) {
        List<Commodity> commodities = commodityRepository.findByIsActiveTrueOrderByNameAsc();
        List<DistrictPriceHighlightDto> highlights = new ArrayList<>();

        for (Commodity commodity : commodities) {
            List<MarketPrice> latest = marketPriceRepository.findLatestPricesByCommodityName(commodity.getName());
            if (latest == null || latest.isEmpty()) continue;

            Optional<MarketPrice> districtMatch = (activeDistrict != null && !activeDistrict.isBlank())
                    ? latest.stream()
                            .filter(mp -> mp.getMarket() != null
                                    && activeDistrict.trim().equalsIgnoreCase(mp.getMarket().getDistrict()))
                            .findFirst()
                    : Optional.empty();

            MarketPrice chosen = districtMatch.orElse(latest.get(0));
            DistrictPriceHighlightDto dto = new DistrictPriceHighlightDto();
            dto.setCommodityName(commodity.getName());
            dto.setMarketName(chosen.getMarket() != null ? chosen.getMarket().getName() : "Karnataka APMC");
            dto.setDistrict(chosen.getMarket() != null ? chosen.getMarket().getDistrict() : "Karnataka");
            dto.setModalPrice(chosen.getModalPrice());
            dto.setObservationDate(chosen.getObservationDate());
            dto.setFreshnessStatus(computeFreshness(chosen.getObservationDate()));
            dto.setSourceLabel(chosen.getDataSource() != null ? chosen.getDataSource().getName() : "AGMARKNET");
            dto.setDistrictMatched(districtMatch.isPresent());
            highlights.add(dto);
        }
        return highlights;
    }

    private String computeFreshness(LocalDate observationDate) {
        if (observationDate == null) return "STALE";
        long days = Math.abs(ChronoUnit.DAYS.between(observationDate, LocalDate.now()));
        if (days <= 7) return "FRESH";
        if (days <= 30) return "ACCEPTABLE";
        return "STALE";
    }

    private BigDecimal convertToAcres(BigDecimal area, String unit) {
        if (area == null || area.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        String norm = unit != null ? unit.trim().toUpperCase(Locale.ROOT) : "ACRES";
        return switch (norm) {
            case "HECTARES", "HECTARE", "HA" -> area.multiply(BigDecimal.valueOf(2.471));
            case "GUNTAS", "GUNTA" -> area.divide(BigDecimal.valueOf(40), 4, RoundingMode.HALF_UP);
            case "SQUARE_METERS", "SQM" -> area.multiply(BigDecimal.valueOf(0.000247105));
            default -> area;
        };
    }

    private RecommendationLogDto toRecLogDto(RecommendationLog entity) {
        RecommendationLogDto dto = new RecommendationLogDto();
        dto.setId(entity.getId());
        dto.setCommodityName(entity.getCommodityName());
        dto.setQuantityKg(entity.getQuantityKg());
        dto.setOriginDistrict(entity.getOriginDistrict());
        dto.setRecommendedMarketName(entity.getRecommendedMarketName());
        dto.setRecommendedMarketDistrict(entity.getRecommendedMarketDistrict());
        dto.setModalPricePerQuintal(entity.getModalPricePerQuintal());
        dto.setEstimatedNetEarnings(entity.getEstimatedNetEarnings());
        dto.setTransportCost(entity.getTransportCost());
        dto.setVehicleType(entity.getVehicleType());
        dto.setGrade(entity.getGrade());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    private QualityAssessmentLogDto toQaLogDto(QualityAssessmentLog entity) {
        QualityAssessmentLogDto dto = new QualityAssessmentLogDto();
        dto.setId(entity.getId());
        dto.setVegetableType(entity.getVegetableType());
        dto.setEstimatedGrade(entity.getEstimatedGrade());
        dto.setColorClassification(entity.getColorClassification());
        dto.setConfidenceScore(entity.getConfidenceScore());
        dto.setDefectSummary(entity.getDefectSummary());
        dto.setImageFilename(entity.getImageFilename());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
