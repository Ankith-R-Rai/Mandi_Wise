package com.mandiwise.scheme;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mandiwise.MandiWiseApplication;
import com.mandiwise.auth.dto.RegisterRequest;
import com.mandiwise.farmer.dto.FarmRequest;
import com.mandiwise.scheme.entity.GovernmentScheme;
import com.mandiwise.scheme.repository.GovernmentSchemeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = MandiWiseApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SchemeInsightControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GovernmentSchemeRepository schemeRepository;

    @Test
    @DisplayName("Guest users can access schemes, filters, insights, and crop rotation endpoints publicly")
    void testGuestPublicEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/schemes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(10)))
                .andExpect(jsonPath("$.data[0].eligibilityMatch").value("INSUFFICIENT_CONTEXT"));

        mockMvc.perform(get("/api/v1/schemes/filters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.districts", hasItem("Kolar")))
                .andExpect(jsonPath("$.data.seasons", hasItems("KHARIF", "RABI", "ZAID")));

        mockMvc.perform(get("/api/v1/schemes/profile-context"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hasFarmProfile").value(false));

        mockMvc.perform(get("/api/v1/insights").param("commodity", "Green Chilli"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.insights", not(empty())))
                .andExpect(jsonPath("$.data.insights[0].sourceLabel").isNotEmpty());

        mockMvc.perform(get("/api/v1/insights/crop-rotation")
                        .param("previousCrop", "Tomato")
                        .param("district", "Kolar")
                        .param("landAreaAcres", "2.5")
                        .param("sortBy", "PROFIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.previousCropFamily").value("Solanaceae"))
                .andExpect(jsonPath("$.data.weatherSnapshot.district").value("Kolar"))
                .andExpect(jsonPath("$.data.suggestions", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.data.suggestions[0].compositeScore").isNumber())
                .andExpect(jsonPath("$.data.suggestions[0].agronomyScore").isNumber())
                .andExpect(jsonPath("$.data.suggestions[0].weatherScore").isNumber())
                .andExpect(jsonPath("$.data.suggestions[0].profitScore").isNumber())
                .andExpect(jsonPath("$.data.suggestions[0].economicSourceLabel").isNotEmpty())
                .andExpect(jsonPath("$.data.missingContextWarnings", not(empty())));
    }

    @Test
    @DisplayName("UNDER_REVIEW scheme is flagged outdated and excluded from potentiallyEligibleOnly=true")
    void testUnderReviewFixtureFlaggedAndExcludedWhenFiltered() throws Exception {
        GovernmentScheme reviewFixture = new GovernmentScheme();
        reviewFixture.setSlug("test-review-circular");
        reviewFixture.setName("Under Review Test Circular");
        reviewFixture.setShortSummary("Test circular");
        reviewFixture.setDescription("Desc");
        reviewFixture.setCategory("INCOME_SUPPORT");
        reviewFixture.setAdministeringDepartment("Dept of Agriculture");
        reviewFixture.setLevel("STATE");
        reviewFixture.setEligibilitySummary("All");
        reviewFixture.setBenefitsSummary("Benefit");
        reviewFixture.setRequiredDocuments("Aadhaar");
        reviewFixture.setApplicationSteps("Step 1");
        reviewFixture.setApplicationUrl("https://raitamitra.karnataka.gov.in");
        reviewFixture.setOfficialSourceLabel("Raitha Mitra");
        reviewFixture.setLastVerifiedAt(OffsetDateTime.now().minusDays(220));
        reviewFixture.setSchemeStatus("UNDER_REVIEW");
        reviewFixture.setActive(true);
        schemeRepository.save(reviewFixture);

        mockMvc.perform(get("/api/v1/schemes")
                        .param("district", "Kolar")
                        .param("landAreaAcres", "3.0")
                        .param("farmerCategory", "SMALL_MARGINAL")
                        .param("irrigationType", "RAINFED")
                        .param("season", "KHARIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.slug=='test-review-circular')].outdated").value(hasItem(true)))
                .andExpect(jsonPath("$.data[?(@.slug=='test-review-circular')].eligibilityMatch")
                        .value(hasItem("PARTIAL_MATCH_CHECK_CRITERIA")));

        mockMvc.perform(get("/api/v1/schemes")
                        .param("potentiallyEligibleOnly", "true")
                        .param("district", "Kolar")
                        .param("landAreaAcres", "3.0")
                        .param("farmerCategory", "SMALL_MARGINAL")
                        .param("irrigationType", "RAINFED")
                        .param("season", "KHARIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.slug=='test-review-circular')]").isEmpty());
    }

    @Test
    @DisplayName("Scheme detail endpoint returns documents/steps for valid ID and 404 for missing ID")
    void testSchemeDetailAnd404() throws Exception {
        UUID validId = schemeRepository.findBySlug("krishi-bhagya-karnataka").orElseThrow().getId();

        mockMvc.perform(get("/api/v1/schemes/" + validId).param("district", "Kolar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.requiredDocuments", not(empty())))
                .andExpect(jsonPath("$.data.applicationSteps", not(empty())))
                .andExpect(jsonPath("$.data.applicationUrl").value("https://raitamitra.karnataka.gov.in"));

        mockMvc.perform(get("/api/v1/schemes/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/api/v1/schemes/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("INVALID_PARAMETER"));

        mockMvc.perform(get("/api/v1/schemes").param("landAreaAcres", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("INVALID_PARAMETER"));
    }

    @Test
    @DisplayName("INACTIVE scheme evaluates to NOT_MATCHING_CRITERIA even when guest farm context is empty")
    void testInactiveSchemeNotMatchingEvenWithEmptyContext() throws Exception {
        GovernmentScheme inactive = new GovernmentScheme();
        inactive.setSlug("test-inactive-scheme");
        inactive.setName("Closed Scheme Fixture");
        inactive.setShortSummary("Closed fixture");
        inactive.setDescription("Desc");
        inactive.setCategory("SUBSIDY_EQUIPMENT");
        inactive.setAdministeringDepartment("Dept of Agriculture");
        inactive.setLevel("STATE");
        inactive.setEligibilitySummary("All");
        inactive.setBenefitsSummary("Closed");
        inactive.setRequiredDocuments("Aadhaar");
        inactive.setApplicationSteps("Closed");
        inactive.setApplicationUrl("https://raitamitra.karnataka.gov.in");
        inactive.setOfficialSourceLabel("Raitha Mitra");
        inactive.setLastVerifiedAt(OffsetDateTime.now().minusDays(10));
        inactive.setSchemeStatus("INACTIVE");
        inactive.setActive(true);
        schemeRepository.save(inactive);

        mockMvc.perform(get("/api/v1/schemes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.slug=='test-inactive-scheme')].eligibilityMatch")
                        .value(hasItem("NOT_MATCHING_CRITERIA")));
    }

    @Test
    @DisplayName("Authenticated farmer profile context resolves district and converts HECTARES to ACRES")
    void testAuthenticatedProfileContextSync() throws Exception {
        RegisterRequest register = new RegisterRequest("kavya@kolar.org", "SecurePassword123!", "Kavya Gowda");
        register.setDistrict("Kolar");
        register.setRole("ROLE_FARMER");

        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode root = objectMapper.readTree(regRes.getResponse().getContentAsString());
        String token = root.path("data").path("token").asText();

        FarmRequest farmReq = new FarmRequest();
        farmReq.setFarmName("Kolar Tomato Plot");
        farmReq.setDistrict("Kolar");
        farmReq.setTaluk("Malur");
        farmReq.setLandArea(new BigDecimal("1.60"));
        farmReq.setLandAreaUnit("HECTARES");

        mockMvc.perform(post("/api/v1/farmers/farms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(farmReq)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/schemes/profile-context")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hasFarmProfile").value(true))
                .andExpect(jsonPath("$.data.district").value("Kolar"))
                .andExpect(jsonPath("$.data.landAreaAcres").value(3.95));
    }
}
