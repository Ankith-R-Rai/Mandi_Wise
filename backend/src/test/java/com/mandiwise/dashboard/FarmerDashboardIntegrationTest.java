package com.mandiwise.dashboard;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mandiwise.MandiWiseApplication;
import com.mandiwise.auth.dto.RegisterRequest;
import com.mandiwise.dashboard.entity.QualityAssessmentLog;
import com.mandiwise.dashboard.entity.RecommendationLog;
import com.mandiwise.dashboard.repository.QualityAssessmentLogRepository;
import com.mandiwise.dashboard.repository.RecommendationLogRepository;
import com.mandiwise.entity.User;
import com.mandiwise.farmer.dto.FarmRequest;
import com.mandiwise.repository.UserRepository;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = MandiWiseApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FarmerDashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RecommendationLogRepository recommendationLogRepository;

    @Autowired
    private QualityAssessmentLogRepository qualityAssessmentLogRepository;

    @Autowired
    private UserRepository userRepository;

    private String registerUser(String email, String name, String district) throws Exception {
        RegisterRequest register = new RegisterRequest(email, "SecurePassword123!", name);
        register.setDistrict(district);
        register.setRole("ROLE_FARMER");

        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode root = objectMapper.readTree(regRes.getResponse().getContentAsString());
        return root.path("data").path("token").asText();
    }

    @Test
    @DisplayName("Unauthenticated caller is rejected from /api/v1/dashboard")
    void testUnauthenticatedDashboardRejected() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Newly registered farmer without farms or history gets 200 OK with empty lists and statewide pulse")
    void testEmptyProfileDashboardGraceful() throws Exception {
        String token = registerUser("freshfarmer@mandiwise.in", "Basavaiah", null);

        mockMvc.perform(get("/api/v1/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.profile.fullName").value("Basavaiah"))
                .andExpect(jsonPath("$.data.farms", hasSize(0)))
                .andExpect(jsonPath("$.data.totalLandAreaAcres").value(0))
                .andExpect(jsonPath("$.data.recentRecommendations", hasSize(0)))
                .andExpect(jsonPath("$.data.recentQualityChecks", hasSize(0)))
                .andExpect(jsonPath("$.data.districtWeather.sourceLabel").isNotEmpty())
                .andExpect(jsonPath("$.data.districtMarketHighlights", not(empty())))
                .andExpect(jsonPath("$.data.eligibleSchemesCount").isNumber());
    }

    @Test
    @DisplayName("Farmer with mixed-unit farms and real history logs gets accurate acreage conversion, live district pulse, and activity logs")
    void testFullIntegratedDashboardWithMixedUnitsAndLogs() throws Exception {
        String token = registerUser("kavya.dash@kolar.org", "Kavya Kolar", "Kolar");
        User user = userRepository.findByEmail("kavya.dash@kolar.org").orElseThrow();

        // Farm 1: 1.0 HECTARES = 2.47 acres
        FarmRequest f1 = new FarmRequest();
        f1.setFarmName("Main Tomato Block");
        f1.setDistrict("Kolar");
        f1.setTaluk("Malur");
        f1.setLandArea(new BigDecimal("1.00"));
        f1.setLandAreaUnit("HECTARES");

        // Farm 2: 20 GUNTAS = 0.50 acres => Total 2.97 acres
        FarmRequest f2 = new FarmRequest();
        f2.setFarmName("North Nursery Patch");
        f2.setDistrict("Kolar");
        f2.setTaluk("Bangarapet");
        f2.setLandArea(new BigDecimal("20.00"));
        f2.setLandAreaUnit("GUNTAS");

        mockMvc.perform(post("/api/v1/farmers/farms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(f1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/farmers/farms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(f2)))
                .andExpect(status().isCreated());

        RecommendationLog rec = new RecommendationLog();
        rec.setUser(user);
        rec.setCommodityName("Tomato");
        rec.setQuantityKg(new BigDecimal("1500.00"));
        rec.setOriginDistrict("Kolar");
        rec.setRecommendedMarketName("Kolar APMC Market");
        rec.setRecommendedMarketDistrict("Kolar");
        rec.setModalPricePerQuintal(new BigDecimal("2450.00"));
        rec.setEstimatedNetEarnings(new BigDecimal("35800.00"));
        rec.setTransportCost(new BigDecimal("950.00"));
        rec.setVehicleType("PICKUP_TRUCK");
        recommendationLogRepository.save(rec);

        QualityAssessmentLog qa = new QualityAssessmentLog();
        qa.setUser(user);
        qa.setVegetableType("Tomato");
        qa.setEstimatedGrade("Grade A");
        qa.setColorClassification("Mature Red");
        qa.setConfidenceScore(new BigDecimal("0.93"));
        qa.setDefectSummary("Minimal surface blemishes");
        qa.setImageFilename("batch_kolar.jpg");
        qualityAssessmentLogRepository.save(qa);

        mockMvc.perform(get("/api/v1/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activeDistrict").value("Kolar"))
                .andExpect(jsonPath("$.data.farms", hasSize(2)))
                .andExpect(jsonPath("$.data.totalLandAreaAcres").value(2.97))
                .andExpect(jsonPath("$.data.recentRecommendations", hasSize(1)))
                .andExpect(jsonPath("$.data.recentRecommendations[0].recommendedMarketName").value("Kolar APMC Market"))
                .andExpect(jsonPath("$.data.recentQualityChecks", hasSize(1)))
                .andExpect(jsonPath("$.data.recentQualityChecks[0].estimatedGrade").value("Grade A"))
                .andExpect(jsonPath("$.data.eligibleSchemesCount").value(greaterThan(0)))
                .andExpect(jsonPath("$.data.topNextCrop.recommendedNextCrop").isNotEmpty());
    }

    @Test
    @DisplayName("Farmer with >5 acres resolves MEDIUM_LARGE eligible schemes cleanly and syncs total acreage with /schemes/profile-context")
    void testMediumLargeFarmerEligibleSchemesAndMultiFarmSync() throws Exception {
        String token = registerUser("mediumlarge@kolar.org", "Suresh Patil", "Kolar");

        FarmRequest f1 = new FarmRequest();
        f1.setFarmName("North Acreage");
        f1.setDistrict("Kolar");
        f1.setLandArea(new BigDecimal("4.00"));
        f1.setLandAreaUnit("ACRES");

        FarmRequest f2 = new FarmRequest();
        f2.setFarmName("East Acreage");
        f2.setDistrict("Kolar");
        f2.setLandArea(new BigDecimal("1.00"));
        f2.setLandAreaUnit("HECTARES");

        mockMvc.perform(post("/api/v1/farmers/farms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(f1)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/farmers/farms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(f2)))
                .andExpect(status().isCreated());

        // Total = 4.00 + 2.471 = 6.47 acres => MEDIUM_LARGE => must match eligible schemes (> 0)
        mockMvc.perform(get("/api/v1/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalLandAreaAcres").value(6.47))
                .andExpect(jsonPath("$.data.eligibleSchemesCount").value(greaterThan(0)));

        mockMvc.perform(get("/api/v1/schemes/profile-context").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.landAreaAcres").value(6.47));
    }
}
