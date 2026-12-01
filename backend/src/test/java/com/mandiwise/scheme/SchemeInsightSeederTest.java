package com.mandiwise.scheme;

import com.mandiwise.MandiWiseApplication;
import com.mandiwise.insight.entity.AgriculturalInsight;
import com.mandiwise.insight.repository.AgriculturalInsightRepository;
import com.mandiwise.insight.repository.CropRotationRuleRepository;
import com.mandiwise.market.repository.CommodityRepository;
import com.mandiwise.scheme.entity.GovernmentScheme;
import com.mandiwise.scheme.repository.GovernmentSchemeRepository;
import com.mandiwise.scheme.service.SchemeInsightDataSeeder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = MandiWiseApplication.class)
@ActiveProfiles("test")
@Transactional
class SchemeInsightSeederTest {

    @Autowired
    private SchemeInsightDataSeeder seeder;

    @Autowired
    private GovernmentSchemeRepository schemeRepository;

    @Autowired
    private AgriculturalInsightRepository insightRepository;

    @Autowired
    private CropRotationRuleRepository rotationRuleRepository;

    @Autowired
    private CommodityRepository commodityRepository;

    @Test
    @DisplayName("Seeder idempotently populates authentic schemes, insights (incl. non-tracked crops), and rotation rules with sources")
    void testSeederIdempotencyAndCoverage() {
        seeder.seedAll();
        seeder.seedAll(); // Verify idempotency on repeated execution

        List<GovernmentScheme> schemes = schemeRepository.findAll();
        assertThat(schemes).hasSize(10);
        assertThat(schemes).allSatisfy(s -> {
            assertThat(s.getOfficialSourceLabel()).isNotBlank();
            assertThat(s.getApplicationUrl()).startsWith("https://");
            assertThat(s.getLastVerifiedAt()).isNotNull();
            assertThat(s.getSchemeStatus()).isEqualTo("ACTIVE");
        });

        assertThat(schemeRepository.findBySlug("krishi-bhagya-karnataka"))
                .isPresent()
                .get()
                .extracting(GovernmentScheme::getLevel)
                .isEqualTo("STATE");

        List<AgriculturalInsight> insights = insightRepository.findDistinctWithCommodities();
        assertThat(insights).hasSize(9);
        assertThat(insights).allSatisfy(i -> {
            assertThat(i.getSourceLabel()).isNotBlank();
            assertThat(i.getLastVerifiedAt()).isNotNull();
        });

        boolean hasGreenChilliWithNullFk = insights.stream()
                .flatMap(i -> i.getInsightCommodities().stream())
                .anyMatch(ic -> "green chilli".equals(ic.getCommodityNormalizedName()) && ic.getCommodity() == null);
        assertThat(hasGreenChilliWithNullFk).isTrue();

        boolean hasTrackedTomatoWithCommodityFk = insights.stream()
                .flatMap(i -> i.getInsightCommodities().stream())
                .anyMatch(ic -> "tomato".equals(ic.getCommodityNormalizedName()) && ic.getCommodity() != null);
        assertThat(hasTrackedTomatoWithCommodityFk).isTrue();

        assertThat(rotationRuleRepository.findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc("tomato"))
                .hasSizeGreaterThanOrEqualTo(2)
                .allSatisfy(rule -> {
                    assertThat(rule.getIdealTempMinC()).isNotNull();
                    assertThat(rule.getIdealTempMaxC()).isNotNull();
                    assertThat(rule.getPriceBasisType()).isNotBlank();
                    assertThat(rule.getExpectedYieldMaxQAcre()).isNotNull();
                    assertThat(rule.getEstimatedCostPerAcre()).isNotNull();
                    assertThat(rule.getEconomicSourceLabel()).isNotBlank();
                });

        assertThat(rotationRuleRepository.findByPreviousCropNormalizedIgnoreCaseOrderByPriorityRankAsc("ragi"))
                .isNotEmpty()
                .anyMatch(rule -> "AGMARKNET_LIVE".equals(rule.getPriceBasisType())
                        && "Tomato".equalsIgnoreCase(rule.getTrackedCommodityName()));

        // Commodities table untouched for APMC-tracked price crops only
        assertThat(commodityRepository.count()).isEqualTo(3);
    }
}
