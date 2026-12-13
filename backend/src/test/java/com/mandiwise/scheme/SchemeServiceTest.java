package com.mandiwise.scheme;

import com.mandiwise.entity.Farm;
import com.mandiwise.entity.FarmerProfile;
import com.mandiwise.entity.User;
import com.mandiwise.repository.FarmRepository;
import com.mandiwise.repository.FarmerProfileRepository;
import com.mandiwise.repository.UserRepository;
import com.mandiwise.scheme.dto.FarmerContextSnapshotDto;
import com.mandiwise.scheme.dto.SchemeContextParams;
import com.mandiwise.scheme.dto.SchemeDto;
import com.mandiwise.scheme.entity.GovernmentScheme;
import com.mandiwise.scheme.repository.GovernmentSchemeRepository;
import com.mandiwise.scheme.service.SchemeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchemeServiceTest {

    @Mock
    private GovernmentSchemeRepository schemeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FarmerProfileRepository farmerProfileRepository;

    @Mock
    private FarmRepository farmRepository;

    private SchemeService schemeService;

    @BeforeEach
    void setUp() {
        schemeService = new SchemeService(schemeRepository, userRepository, farmerProfileRepository, farmRepository);
    }

    private GovernmentScheme buildScheme(String slug, String status, OffsetDateTime verifiedAt) {
        GovernmentScheme s = new GovernmentScheme();
        s.setId(UUID.randomUUID());
        s.setSlug(slug);
        s.setName("Test Scheme " + slug);
        s.setShortSummary("Short summary");
        s.setDescription("Full description");
        s.setCategory("IRRIGATION");
        s.setAdministeringDepartment("Dept of Agriculture");
        s.setLevel("STATE");
        s.setState("Karnataka");
        s.setEligibilitySummary("Eligibility summary");
        s.setAdditionalConditionsText("Aadhaar e-KYC required;RTC check required");
        s.setBenefitsSummary("Benefit summary");
        s.setRequiredDocuments("Aadhaar;RTC");
        s.setApplicationSteps("Step 1;Step 2");
        s.setApplicationUrl("https://raitamitra.karnataka.gov.in");
        s.setEligibleFarmerCategories("ALL");
        s.setEligibleIrrigationTypes("ALL");
        s.setApplicableSeasons("ALL");
        s.setTargetDistricts("ALL");
        s.setTargetCrops("ALL");
        s.setOfficialSourceLabel("Karnataka Raitha Mitra");
        s.setLastVerifiedAt(verifiedAt);
        s.setSchemeStatus(status);
        s.setActive(true);
        return s;
    }

    @Test
    @DisplayName("All-empty context returns INSUFFICIENT_CONTEXT even for universal ALL schemes")
    void testEmptyContextReturnsInsufficientContextEvenForUniversalSchemes() {
        GovernmentScheme universal = buildScheme("pm-kisan", "ACTIVE", OffsetDateTime.now().minusDays(5));
        when(schemeRepository.findByIsActiveTrueOrderByNameAsc()).thenReturn(List.of(universal));

        List<SchemeDto> results = schemeService.getSchemes(null, null, null, null, true, false, new SchemeContextParams());

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getEligibilityMatch()).isEqualTo("INSUFFICIENT_CONTEXT");
        assertThat(results.get(0).getMissingContextFields()).isNotEmpty();
        assertThat(results.get(0).getAdvisoryDisclaimer()).contains("potential eligibility");
    }

    @Test
    @DisplayName("Small marginal rainfed farmer context matches Krishi Bhagya / PMKSY rules cleanly")
    void testSmallMarginalRainfedKarnatakaContextMatchesPotentiallyEligible() {
        GovernmentScheme kb = buildScheme("krishi-bhagya", "ACTIVE", OffsetDateTime.now().minusDays(10));
        kb.setMinLandAreaAcres(new BigDecimal("1.00"));
        kb.setMaxLandAreaAcres(new BigDecimal("5.00"));
        kb.setEligibleFarmerCategories("SMALL_MARGINAL");
        kb.setEligibleIrrigationTypes("RAINFED,DRIP");
        kb.setApplicableSeasons("KHARIF,RABI");
        when(schemeRepository.findByIsActiveTrueOrderByNameAsc()).thenReturn(List.of(kb));

        SchemeContextParams ctx = new SchemeContextParams("Kolar", new BigDecimal("3.50"), "SMALL_MARGINAL", "RAINFED", "KHARIF", "Tomato");
        List<SchemeDto> results = schemeService.getSchemes(null, null, null, null, true, false, ctx);

        assertThat(results).hasSize(1);
        SchemeDto dto = results.get(0);
        assertThat(dto.getEligibilityMatch()).isEqualTo("POTENTIALLY_ELIGIBLE");
        assertThat(dto.getMatchReasons()).isNotEmpty();
        assertThat(dto.getAdditionalConditionsToVerify()).containsExactly("Aadhaar e-KYC required", "RTC check required");
        assertThat(dto.isOutdated()).isFalse();
    }

    @Test
    @DisplayName("Land area exceeding cap triggers NOT_MATCHING_CRITERIA with unmet criteria explanation")
    void testLandAreaExceedingCapCausesMismatch() {
        GovernmentScheme pmksy = buildScheme("pmksy", "ACTIVE", OffsetDateTime.now().minusDays(10));
        pmksy.setMaxLandAreaAcres(new BigDecimal("5.00"));
        when(schemeRepository.findByIsActiveTrueOrderByNameAsc()).thenReturn(List.of(pmksy));

        SchemeContextParams ctx = new SchemeContextParams("Kolar", new BigDecimal("8.00"), "MEDIUM_LARGE", "BOREWELL", "KHARIF", "Tomato");
        List<SchemeDto> results = schemeService.getSchemes(null, null, null, null, true, false, ctx);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getEligibilityMatch()).isEqualTo("NOT_MATCHING_CRITERIA");
        assertThat(results.get(0).getUnmetCriteria()).anyMatch(msg -> msg.contains("5.00"));
    }

    @Test
    @DisplayName("UNDER_REVIEW or >180 day stale scheme is flagged outdated and excluded when potentiallyEligibleOnly=true")
    void testUnderReviewOrStaleSchemeIsFlaggedOutdatedAndExcludedFromEligibleOnly() {
        GovernmentScheme underReview = buildScheme("old-review", "UNDER_REVIEW", OffsetDateTime.now().minusDays(20));
        GovernmentScheme staleActive = buildScheme("stale-190d", "ACTIVE", OffsetDateTime.now().minusDays(200));
        GovernmentScheme currentActive = buildScheme("current", "ACTIVE", OffsetDateTime.now().minusDays(15));
        when(schemeRepository.findByIsActiveTrueOrderByNameAsc()).thenReturn(List.of(underReview, staleActive, currentActive));

        SchemeContextParams ctx = new SchemeContextParams("Kolar", new BigDecimal("2.00"), "SMALL_MARGINAL", "RAINFED", "KHARIF", "Tomato");

        List<SchemeDto> all = schemeService.getSchemes(null, null, null, null, true, false, ctx);
        assertThat(all).hasSize(3);
        assertThat(all.stream().filter(s -> s.getSlug().equals("old-review")).findFirst().get().isOutdated()).isTrue();
        assertThat(all.stream().filter(s -> s.getSlug().equals("old-review")).findFirst().get().getEligibilityMatch())
                .isEqualTo("PARTIAL_MATCH_CHECK_CRITERIA");
        assertThat(all.stream().filter(s -> s.getSlug().equals("stale-190d")).findFirst().get().isOutdated()).isTrue();

        List<SchemeDto> eligibleOnly = schemeService.getSchemes(null, null, null, null, true, true, ctx);
        assertThat(eligibleOnly).extracting(SchemeDto::getSlug).containsExactly("current");
    }

    @Test
    @DisplayName("Profile sync converts HECTARES and GUNTAS land units accurately to ACRES")
    void testProfileContextConvertsHectaresAndGuntasToAcres() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("farmer@kolar.in");

        FarmerProfile profile = new FarmerProfile(user, "Kolar", "Malur", "Vokkaleri");
        profile.setId(UUID.randomUUID());
        profile.setPreferredLanguage("KN");

        Farm hectareFarm = new Farm(profile, "Main Plot", "Kolar");
        hectareFarm.setLandArea(new BigDecimal("1.50"));
        hectareFarm.setLandAreaUnit("HECTARES");

        when(userRepository.findByEmail("farmer@kolar.in")).thenReturn(Optional.of(user));
        when(farmerProfileRepository.findByUserId(user.getId())).thenReturn(Optional.of(profile));
        when(farmRepository.findByFarmerProfileIdOrderByCreatedAtAsc(profile.getId())).thenReturn(List.of(hectareFarm));

        FarmerContextSnapshotDto snapshot = schemeService.getProfileContext("farmer@kolar.in");
        assertThat(snapshot.isHasFarmProfile()).isTrue();
        assertThat(snapshot.getDistrict()).isEqualTo("Kolar");
        assertThat(snapshot.getLandAreaAcres()).isEqualByComparingTo(new BigDecimal("3.71"));

        Farm guntaFarm = new Farm(profile, "Small Plot", "Mysuru");
        guntaFarm.setLandArea(new BigDecimal("80.00"));
        guntaFarm.setLandAreaUnit("GUNTAS");
        when(farmRepository.findByFarmerProfileIdOrderByCreatedAtAsc(profile.getId())).thenReturn(List.of(guntaFarm));

        FarmerContextSnapshotDto guntaSnapshot = schemeService.getProfileContext("farmer@kolar.in");
        assertThat(guntaSnapshot.getLandAreaAcres()).isEqualByComparingTo(new BigDecimal("2.00"));
    }
}
