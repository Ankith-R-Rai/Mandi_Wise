package com.mandiwise.insight;

import com.mandiwise.insight.dto.AgriculturalInsightDto;
import com.mandiwise.insight.dto.CropRotationResponseDto;
import com.mandiwise.insight.dto.InsightsOverviewResponseDto;
import com.mandiwise.insight.entity.AgriculturalInsight;
import com.mandiwise.insight.entity.CropRotationRule;
import com.mandiwise.insight.entity.InsightCommodity;
import com.mandiwise.insight.repository.AgriculturalInsightRepository;
import com.mandiwise.insight.repository.CropRotationRuleRepository;
import com.mandiwise.insight.service.InsightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InsightServiceTest {

    @Mock
    private AgriculturalInsightRepository insightRepository;

    @Mock
    private CropRotationRuleRepository rotationRuleRepository;

    private InsightService insightService;

    @BeforeEach
    void setUp() {
        insightService = new InsightService(insightRepository, rotationRuleRepository);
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
}
