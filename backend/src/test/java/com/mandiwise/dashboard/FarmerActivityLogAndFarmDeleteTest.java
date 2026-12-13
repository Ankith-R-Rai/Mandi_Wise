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
import com.mandiwise.repository.FarmRepository;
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
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = MandiWiseApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FarmerActivityLogAndFarmDeleteTest {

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

    @Autowired
    private FarmRepository farmRepository;

    private String registerAndGetToken(String email, String name) throws Exception {
        RegisterRequest register = new RegisterRequest(email, "SecurePassword123!", name);
        register.setDistrict("Kolar");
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
    @DisplayName("Activity log repositories persist and return top 5 logs in descending creation order")
    void testActivityLogRepositoriesOrdering() {
        User user = new User();
        user.setEmail("logtest@mandiwise.in");
        user.setPasswordHash("hashed");
        user.setFullName("Log Tester");
        user = userRepository.save(user);

        RecommendationLog older = new RecommendationLog();
        older.setUser(user);
        older.setCommodityName("Tomato");
        older.setQuantityKg(BigDecimal.valueOf(1000));
        older.setOriginDistrict("Kolar");
        older.setRecommendedMarketName("Kolar APMC");
        older.setRecommendedMarketDistrict("Kolar");
        older.setModalPricePerQuintal(BigDecimal.valueOf(2200));
        older.setEstimatedNetEarnings(BigDecimal.valueOf(21500));
        older.setTransportCost(BigDecimal.valueOf(500));
        older.setCreatedAt(Instant.now().minusSeconds(120));
        recommendationLogRepository.save(older);

        RecommendationLog newer = new RecommendationLog();
        newer.setUser(user);
        newer.setCommodityName("Onion");
        newer.setQuantityKg(BigDecimal.valueOf(1500));
        newer.setOriginDistrict("Dharwad");
        newer.setRecommendedMarketName("Hubballi APMC");
        newer.setRecommendedMarketDistrict("Dharwad");
        newer.setModalPricePerQuintal(BigDecimal.valueOf(2600));
        newer.setEstimatedNetEarnings(BigDecimal.valueOf(38000));
        newer.setTransportCost(BigDecimal.valueOf(1000));
        newer.setCreatedAt(Instant.now());
        recommendationLogRepository.save(newer);

        List<RecommendationLog> recentRecs = recommendationLogRepository.findTop5ByUserIdOrderByCreatedAtDesc(user.getId());
        assertThat(recentRecs).hasSize(2);
        assertThat(recentRecs.get(0).getCommodityName()).isEqualTo("Onion");

        QualityAssessmentLog qa = new QualityAssessmentLog();
        qa.setUser(user);
        qa.setVegetableType("Tomato");
        qa.setEstimatedGrade("Grade A");
        qa.setColorClassification("Ripe Red");
        qa.setConfidenceScore(BigDecimal.valueOf(0.91));
        qa.setDefectSummary("No major defects");
        qa.setImageFilename("crate1.jpg");
        qualityAssessmentLogRepository.save(qa);

        assertThat(qualityAssessmentLogRepository.findTop5ByUserIdOrderByCreatedAtDesc(user.getId()))
                .hasSize(1)
                .first()
                .extracting(QualityAssessmentLog::getEstimatedGrade)
                .isEqualTo("Grade A");
    }

    @Test
    @DisplayName("Farmer can delete own farm and cannot delete another farmer's farm")
    void testFarmDeleteOwnershipEnforcement() throws Exception {
        String ownerToken = registerAndGetToken("owner1@kolar.org", "Ramesh Owner");
        String intruderToken = registerAndGetToken("intruder1@kolar.org", "Intruder User");

        FarmRequest farmReq = new FarmRequest();
        farmReq.setFarmName("Malur Tomato Plot");
        farmReq.setDistrict("Kolar");
        farmReq.setTaluk("Malur");
        farmReq.setLandArea(new BigDecimal("2.50"));
        farmReq.setLandAreaUnit("ACRES");

        MvcResult farmRes = mockMvc.perform(post("/api/v1/farmers/farms")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(farmReq)))
                .andExpect(status().isCreated())
                .andReturn();

        UUID farmId = UUID.fromString(objectMapper.readTree(farmRes.getResponse().getContentAsString())
                .path("data").path("id").asText());

        // Foreign farmer must receive 403 and farm remains untouched
        mockMvc.perform(delete("/api/v1/farmers/farms/" + farmId)
                        .header("Authorization", "Bearer " + intruderToken))
                .andExpect(status().isForbidden());
        assertThat(farmRepository.findById(farmId)).isPresent();

        // Owner can delete cleanly
        mockMvc.perform(delete("/api/v1/farmers/farms/" + farmId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        assertThat(farmRepository.findById(farmId)).isEmpty();
    }
}
