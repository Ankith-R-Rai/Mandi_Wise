package com.mandiwise.insight;

import com.mandiwise.insight.dto.AgriculturalInsightDto;
import com.mandiwise.insight.dto.CropRotationResponseDto;
import com.mandiwise.insight.dto.DistrictWeatherSnapshotDto;
import com.mandiwise.insight.dto.InsightsOverviewResponseDto;
import com.mandiwise.insight.entity.AgriculturalInsight;
import com.mandiwise.insight.entity.CropRotationRule;
import com.mandiwise.insight.entity.InsightCommodity;
import com.mandiwise.insight.repository.AgriculturalInsightRepository;
import com.mandiwise.insight.repository.CropRotationRuleRepository;
import com.mandiwise.insight.service.InsightService;
import com.mandiwise.insight.service.WeatherForecastService;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.entity.Market;
import com.mandiwise.market.entity.MarketPrice;
import com.mandiwise.market.repository.MarketPriceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InsightServiceTest {

    @Mock
    private AgriculturalInsightRepository insightRepository;

    @Mock
    private CropRotationRuleRepository rotationRuleRepository;

    @Mock
    private WeatherForecastService weatherForecastService;

    @Mock
    private MarketPriceRepository marketPriceRepository;

    private InsightService insightService;

    @BeforeEach
    void setUp() {
        DistrictWeatherSnapshotDto defaultWeather = new DistrictWeatherSnapshotDto();
        defaultWeather.setDistrict("Karnataka (Statewide)");
        defaultWeather.setAvgTempMinC(18.0);
        defaultWeather.setAvgTempMaxC(29.0);
        defaultWeather.setTotalRain14dMm(25.0);
        defaultWeather.setRainyDaysCount(2);
        defaultWeather.setOutlookWindowLabel("Next 14 days (Live Forecast)");
        defaultWeather.setLiveForecast(true);
        defaultWeather.setSourceLabel("Open-Meteo Forecast API");
        lenient().when(weatherForecastService.get14DayOutlook(any(), any())).thenReturn(defaultWeather);

        insightService = new InsightService(
                insightRepository,
                rotationRuleRepository,
                weatherForecastService,
                marketPriceRepository);
    }

    @Test
    @DisplayName("Insights filter by Green Chilli (untracked APMC crop) and preserve reliability tier & district tagging")
    void testInsightsFilterByGreenChilliAndDistrictTagging() {
        AgriculturalInsight chilli = new AgriculturalInsight();
        chilli.setId(UUID.randomUUID());
        chilli.setSlug("chilli-thrips");
        chilli.setTitle("Black Thrips IPM");
        chilli.setCategory("PEST_DISEASE");
        chilli.setSummary("Summary");
        chilli.setContent("Detailed IPM steps");
        chilli.setDistrict("Dharwad");
        chilli.setApplicableSoilTypes("BLACK_COTTON,RED_LOAM");
        chilli.setApplicableSeasons("KHARIF");
        chilli.setSourceLabel("UAS Bengaluru & ICAR-IIHR");
        chilli.setReliabilityTier("OFFICIAL_EXTENSION");
        chilli.setPublicationStatus("PUBLISHED");
        chilli.setLastVerifiedAt(OffsetDateTime.now().minusDays(10));
        chilli.addCommodityTag(new InsightCommodity(null, "green chilli", "Green Chilli"));

        AgriculturalInsight potato = new AgriculturalInsight();
        potato.setId(UUID.randomUUID());
        potato.setSlug("potato-blight");
        potato.setTitle("Late Blight IDM");
        potato.setCategory("PEST_DISEASE");
        potato.setSummary("Summary");
        potato.setContent("Detailed IDM");
        potato.setApplicableSoilTypes("ALL");
        potato.setApplicableSeasons("ALL");
        potato.setSourceLabel("ICAR-CPRI");
        potato.setReliabilityTier("OFFICIAL_EXTENSION");
        potato.setPublicationStatus("PUBLISHED");
        potato.setLastVerifiedAt(OffsetDateTime.now().minusDays(10));
        potato.addCommodityTag(new InsightCommodity(null, "potato", "Potato"));

        when(insightRepository.findDistinctWithCommodities()).thenReturn(List.of(chilli, potato));

        InsightsOverviewResponseDto res = insightService.getInsights("Green Chilli", null, "Dharwad", null, null, null, null);

        assertThat(res.getInsights()).hasSize(1);
        AgriculturalInsightDto dto = res.getInsights().get(0);
        assertThat(dto.getSlug()).isEqualTo("chilli-thrips");
        assertThat(dto.isDistrictSpecific()).isTrue();
        assertThat(dto.isPersonalizedMatch()).isTrue();
        assertThat(dto.getReliabilityTier()).isEqualTo("OFFICIAL_EXTENSION");
        assertThat(dto.getCommodities()).containsExactly("Green Chilli");
        assertThat(res.getMissingContextNotices()).isNotEmpty();
    }

    @Test
    @DisplayName("Crop rotation surfaces explicit missing-context warnings when soil, irrigation, or season are omitted")
    void testCropRotationWithMissingSoilIrrigationSeasonSurfacesExplicitWarnings() {
        CropRotationRule ragi = new CropRotationRule();
        ragi.setId(UUID.randomUUID());
        ragi.setSlug("tomato-to-ragi");
        ragi.setPreviousCropNormalized("tomato");
        ragi.setPreviousCropFamily("Solanaceae");
        ragi.setRecommendedNextCrop("Finger Millet (Ragi)");
        ragi.setRecommendedFamily("Poaceae");
        ragi.setSuitableSoilTypes("RED_LOAM");
        ragi.setSuitableSeasons("KHARIF");
        ragi.setSuitableIrrigationTypes("RAINFED");
        ragi.setPriorityRank(1);
        ragi.setAgronomicRationale("Interrupts bacterial wilt.");
        ragi.setSoilBenefitSummary("Restores tilth.");
        ragi.setCautionsAndLimitations("Not a guaranteed yield or profit outcome.");
        ragi.setSourceLabel("ICAR-IIHR & UAS Bengaluru");
        ragi.setLastVerifiedAt(OffsetDateTime.now().minusDays(5));

        when(rotationRuleRepository.findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc("tomato"))
                .thenReturn(List.of(ragi));

        CropRotationResponseDto res = insightService.getCropRotationSuggestions("Tomato", "Kolar", null, null, null);

        assertThat(res.getPreviousCrop()).isEqualTo("Tomato");
        assertThat(res.getPreviousCropFamily()).isEqualTo("Solanaceae");
        assertThat(res.getSuggestions()).hasSize(1);
        assertThat(res.getMissingContextWarnings())
                .anyMatch(w -> w.toLowerCase().contains("soil type"))
                .anyMatch(w -> w.toLowerCase().contains("irrigation"))
                .anyMatch(w -> w.toLowerCase().contains("season"));
        assertThat(res.getAdvisoryDisclaimer()).contains("not a guaranteed yield or profit prediction");
    }

    @Test
    @DisplayName("Crop rotation ranks rules matching soil and season higher")
    void testCropRotationRanksMatchingSoilAndSeasonHighest() {
        CropRotationRule fallback = new CropRotationRule();
        fallback.setId(UUID.randomUUID());
        fallback.setSlug("onion-to-chickpea");
        fallback.setPreviousCropNormalized("onion");
        fallback.setPreviousCropFamily("Amaryllidaceae");
        fallback.setRecommendedNextCrop("Chickpea");
        fallback.setRecommendedFamily("Fabaceae");
        fallback.setSuitableSoilTypes("BLACK_COTTON");
        fallback.setSuitableSeasons("RABI");
        fallback.setSuitableIrrigationTypes("RAINFED");
        fallback.setPriorityRank(1);
        fallback.setAgronomicRationale("Rabi pulse break");
        fallback.setSoilBenefitSummary("Nitrogen fixation");
        fallback.setCautionsAndLimitations("Drainage needed");
        fallback.setSourceLabel("ICAR-DOGR");
        fallback.setLastVerifiedAt(OffsetDateTime.now().minusDays(5));

        CropRotationRule kharifMatch = new CropRotationRule();
        kharifMatch.setId(UUID.randomUUID());
        kharifMatch.setSlug("onion-to-sorghum");
        kharifMatch.setPreviousCropNormalized("onion");
        kharifMatch.setPreviousCropFamily("Amaryllidaceae");
        kharifMatch.setRecommendedNextCrop("Sorghum (Jowar)");
        kharifMatch.setRecommendedFamily("Poaceae");
        kharifMatch.setSuitableSoilTypes("RED_LOAM");
        kharifMatch.setSuitableSeasons("KHARIF");
        kharifMatch.setSuitableIrrigationTypes("RAINFED");
        kharifMatch.setPriorityRank(2);
        kharifMatch.setAgronomicRationale("Kharif cereal break");
        kharifMatch.setSoilBenefitSummary("Deep root aeration");
        kharifMatch.setCautionsAndLimitations("Destroy debris first");
        kharifMatch.setSourceLabel("ICAR-DOGR");
        kharifMatch.setLastVerifiedAt(OffsetDateTime.now().minusDays(5));

        when(rotationRuleRepository.findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc("onion"))
                .thenReturn(List.of(fallback, kharifMatch));

        CropRotationResponseDto res = insightService.getCropRotationSuggestions("Onion", "Dharwad", "RED_LOAM", "RAINFED", "KHARIF");

        assertThat(res.getSuggestions()).hasSize(2);
        assertThat(res.getSuggestions().get(0).getRecommendedNextCrop()).isEqualTo("Sorghum (Jowar)");
        assertThat(res.getSuggestions().get(0).getMatchedConditions()).contains("Soil: RED LOAM", "Season: KHARIF", "Irrigation: RAINFED");
        assertThat(res.getMissingContextWarnings()).isEmpty();
    }

    @Test
    @DisplayName("Unsupported crop returns empty suggestions and explicit limitation notice without fabricating rules")
    void testUnknownCropReturnsEmptySuggestionsWithLimitationNotice() {
        when(rotationRuleRepository.findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc("saffron"))
                .thenReturn(List.of());

        CropRotationResponseDto res = insightService.getCropRotationSuggestions("Saffron", null, null, null, null);

        assertThat(res.getSuggestions()).isEmpty();
        assertThat(res.getMissingContextWarnings()).anyMatch(w -> w.contains("No verified Karnataka crop rotation rule"));
    }

    @Test
    @DisplayName("Insights sort personalized context matches and district-specific advisories before general ones")
    void testInsightsSortPersonalizedAndDistrictSpecificFirst() {
        AgriculturalInsight general = new AgriculturalInsight();
        general.setId(UUID.randomUUID());
        general.setSlug("general-soil");
        general.setTitle("General Karnataka Advisory");
        general.setCategory("SOIL_NUTRITION");
        general.setSummary("General summary");
        general.setContent("General content");
        general.setApplicableSoilTypes("ALL");
        general.setApplicableSeasons("ALL");
        general.setSourceLabel("ICAR-IIHR");
        general.setReliabilityTier("OFFICIAL_EXTENSION");
        general.setPublicationStatus("PUBLISHED");
        general.setLastVerifiedAt(OffsetDateTime.now().minusDays(5));

        AgriculturalInsight statePersonalized = new AgriculturalInsight();
        statePersonalized.setId(UUID.randomUUID());
        statePersonalized.setSlug("state-personalized");
        statePersonalized.setTitle("Red Loam Tomato Advisory");
        statePersonalized.setCategory("CROP_PLANNING");
        statePersonalized.setSummary("Summary");
        statePersonalized.setContent("Content");
        statePersonalized.setApplicableSoilTypes("RED_LOAM");
        statePersonalized.setApplicableSeasons("KHARIF");
        statePersonalized.setSourceLabel("UAS Bengaluru");
        statePersonalized.setReliabilityTier("OFFICIAL_EXTENSION");
        statePersonalized.setPublicationStatus("PUBLISHED");
        statePersonalized.setLastVerifiedAt(OffsetDateTime.now().minusDays(5));

        AgriculturalInsight districtPersonalized = new AgriculturalInsight();
        districtPersonalized.setId(UUID.randomUUID());
        districtPersonalized.setSlug("kolar-personalized");
        districtPersonalized.setTitle("Kolar District Advisory");
        districtPersonalized.setCategory("PEST_DISEASE");
        districtPersonalized.setSummary("Kolar summary");
        districtPersonalized.setContent("Kolar content");
        districtPersonalized.setDistrict("Kolar");
        districtPersonalized.setApplicableSoilTypes("RED_LOAM");
        districtPersonalized.setApplicableSeasons("KHARIF");
        districtPersonalized.setSourceLabel("ICAR-KVK Kolar");
        districtPersonalized.setReliabilityTier("OFFICIAL_EXTENSION");
        districtPersonalized.setPublicationStatus("PUBLISHED");
        districtPersonalized.setLastVerifiedAt(OffsetDateTime.now().minusDays(5));

        when(insightRepository.findDistinctWithCommodities())
                .thenReturn(List.of(general, statePersonalized, districtPersonalized));

        InsightsOverviewResponseDto res = insightService.getInsights(null, null, "Kolar", "RED_LOAM", "KHARIF", null, null);

        assertThat(res.getInsights())
                .extracting(AgriculturalInsightDto::getSlug)
                .containsExactly("kolar-personalized", "state-personalized", "general-soil");
    }

    @Test
    @DisplayName("Multi-factor crop rotation combines AGMARKNET live prices, 14-day weather fit, farm acres scaling, and sortBy=PROFIT")
    void testMultiFactorProfitWeatherAndLiveAgmarknetSorting() {
        CropRotationRule tomatoRule = new CropRotationRule();
        tomatoRule.setId(UUID.randomUUID());
        tomatoRule.setSlug("ragi-to-tomato");
        tomatoRule.setPreviousCropNormalized("ragi");
        tomatoRule.setPreviousCropFamily("Poaceae");
        tomatoRule.setRecommendedNextCrop("Tomato");
        tomatoRule.setRecommendedFamily("Solanaceae");
        tomatoRule.setSuitableSoilTypes("RED_LOAM");
        tomatoRule.setSuitableSeasons("RABI");
        tomatoRule.setSuitableIrrigationTypes("DRIP");
        tomatoRule.setPriorityRank(1);
        tomatoRule.setAgronomicRationale("Low wilt pressure after Ragi");
        tomatoRule.setSoilBenefitSummary("Friable soil");
        tomatoRule.setCautionsAndLimitations("Needs drip irrigation");
        tomatoRule.setSourceLabel("ICAR-IIHR");
        tomatoRule.setLastVerifiedAt(OffsetDateTime.now().minusDays(2));
        tomatoRule.setIdealTempMinC(BigDecimal.valueOf(18.0));
        tomatoRule.setIdealTempMaxC(BigDecimal.valueOf(30.0));
        tomatoRule.setIdealRain14dMinMm(BigDecimal.valueOf(5.0));
        tomatoRule.setIdealRain14dMaxMm(BigDecimal.valueOf(65.0));
        tomatoRule.setPriceBasisType("AGMARKNET_LIVE");
        tomatoRule.setTrackedCommodityName("Tomato");
        tomatoRule.setReferencePricePerQuintal(BigDecimal.valueOf(1800.0));
        tomatoRule.setExpectedYieldMinQAcre(BigDecimal.valueOf(90.0));
        tomatoRule.setExpectedYieldMaxQAcre(BigDecimal.valueOf(120.0));
        tomatoRule.setEstimatedCostPerAcre(BigDecimal.valueOf(72000.0));
        tomatoRule.setEconomicSourceLabel("Live AGMARKNET + UAS Bengaluru");

        CropRotationRule groundnutRule = new CropRotationRule();
        groundnutRule.setId(UUID.randomUUID());
        groundnutRule.setSlug("ragi-to-groundnut");
        groundnutRule.setPreviousCropNormalized("ragi");
        groundnutRule.setPreviousCropFamily("Poaceae");
        groundnutRule.setRecommendedNextCrop("Groundnut");
        groundnutRule.setRecommendedFamily("Fabaceae");
        groundnutRule.setSuitableSoilTypes("RED_LOAM");
        groundnutRule.setSuitableSeasons("RABI");
        groundnutRule.setSuitableIrrigationTypes("DRIP");
        groundnutRule.setPriorityRank(2);
        groundnutRule.setAgronomicRationale("Nitrogen fixation");
        groundnutRule.setSoilBenefitSummary("Legume nodulation");
        groundnutRule.setCautionsAndLimitations("Avoid waterlogging");
        groundnutRule.setSourceLabel("UAS Bengaluru");
        groundnutRule.setLastVerifiedAt(OffsetDateTime.now().minusDays(2));
        groundnutRule.setIdealTempMinC(BigDecimal.valueOf(22.0));
        groundnutRule.setIdealTempMaxC(BigDecimal.valueOf(33.0));
        groundnutRule.setIdealRain14dMinMm(BigDecimal.valueOf(20.0));
        groundnutRule.setIdealRain14dMaxMm(BigDecimal.valueOf(95.0));
        groundnutRule.setPriceBasisType("GOVT_MSP");
        groundnutRule.setReferencePricePerQuintal(BigDecimal.valueOf(7263.0));
        groundnutRule.setExpectedYieldMinQAcre(BigDecimal.valueOf(3.5));
        groundnutRule.setExpectedYieldMaxQAcre(BigDecimal.valueOf(5.5));
        groundnutRule.setEstimatedCostPerAcre(BigDecimal.valueOf(21000.0));
        groundnutRule.setEconomicSourceLabel("GoI CCEA MSP 2025-26");

        DistrictWeatherSnapshotDto kolarWeather = new DistrictWeatherSnapshotDto();
        kolarWeather.setDistrict("Kolar");
        kolarWeather.setAvgTempMinC(18.5);
        kolarWeather.setAvgTempMaxC(28.0);
        kolarWeather.setTotalRain14dMm(12.0);
        kolarWeather.setRainyDaysCount(1);
        kolarWeather.setLiveForecast(true);
        kolarWeather.setSourceLabel("Open-Meteo Forecast API");
        when(weatherForecastService.get14DayOutlook("Kolar", "RABI")).thenReturn(kolarWeather);

        Market kolarMarket = new Market();
        kolarMarket.setDistrict("Kolar");
        kolarMarket.setName("Kolar APMC");
        Commodity tomato = new Commodity();
        tomato.setName("Tomato");
        MarketPrice mp = new MarketPrice();
        mp.setCommodity(tomato);
        mp.setMarket(kolarMarket);
        mp.setObservationDate(LocalDate.now());
        mp.setModalPrice(BigDecimal.valueOf(2500.00));
        when(marketPriceRepository.findLatestPricesByCommodityName("Tomato")).thenReturn(List.of(mp));

        when(rotationRuleRepository.findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc("ragi"))
                .thenReturn(List.of(tomatoRule, groundnutRule));

        CropRotationResponseDto res = insightService.getCropRotationSuggestions(
                "Ragi", "Kolar", "RED_LOAM", "DRIP", "RABI", BigDecimal.valueOf(2.0), "PROFIT");

        assertThat(res.getWeatherSnapshot()).isNotNull();
        assertThat(res.getWeatherSnapshot().getDistrict()).isEqualTo("Kolar");
        assertThat(res.getSuggestions()).hasSize(2);
        assertThat(res.getSuggestions().get(0).getRecommendedNextCrop()).isEqualTo("Tomato");
        assertThat(res.getSuggestions().get(0).getEstimatedPricePerQuintal()).isEqualByComparingTo("2500.00");
        // (2500 * 90) - 72000 = 153000/acre => 306000 for 2.0 acres
        assertThat(res.getSuggestions().get(0).getEstimatedNetMinPerAcre()).isEqualByComparingTo("153000.00");
        assertThat(res.getSuggestions().get(0).getEstimatedTotalNetMinForFarm()).isEqualByComparingTo("306000.00");
        assertThat(res.getSuggestions().get(0).getCompositeScore()).isBetween(1, 100);
        assertThat(res.getSuggestions().get(0).getWeatherScore()).isGreaterThan(res.getSuggestions().get(1).getWeatherScore());

        // Unknown sortBy falls back cleanly to COMPOSITE without error
        CropRotationResponseDto fallbackSort = insightService.getCropRotationSuggestions(
                "Ragi", "Kolar", "RED_LOAM", "DRIP", "RABI", null, "UNKNOWN_SORT");
        assertThat(fallbackSort.getSortBy()).isEqualTo("COMPOSITE");
    }
}
