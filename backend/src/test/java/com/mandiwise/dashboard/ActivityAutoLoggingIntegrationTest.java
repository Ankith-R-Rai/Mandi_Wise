package com.mandiwise.dashboard;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mandiwise.MandiWiseApplication;
import com.mandiwise.auth.dto.RegisterRequest;
import com.mandiwise.dashboard.repository.QualityAssessmentLogRepository;
import com.mandiwise.dashboard.repository.RecommendationLogRepository;
import com.mandiwise.dashboard.service.FarmerActivityLogService;
import com.mandiwise.quality.dto.QualityAnalysisResponseDto;
import com.mandiwise.recommendation.dto.RecommendationRequest;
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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = MandiWiseApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ActivityAutoLoggingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RecommendationLogRepository recommendationLogRepository;

    @Autowired
    private QualityAssessmentLogRepository qualityAssessmentLogRepository;

    @Autowired
    private FarmerActivityLogService activityLogService;

    @Test
    @DisplayName("Authenticated /recommendations/compare persists recommendation log; anonymous guest call remains stateless")
    void testRecommendationCompareAutoLoggingIsolation() throws Exception {
        long initialCount = recommendationLogRepository.count();

        RecommendationRequest req = new RecommendationRequest("Tomato", BigDecimal.valueOf(1200), "Kolar");

        // 1. Guest call creates 0 rows
        mockMvc.perform(post("/api/v1/recommendations/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topRecommendation").exists());
        assertThat(recommendationLogRepository.count()).isEqualTo(initialCount);

        // 2. Register authenticated farmer & call /compare
        RegisterRequest register = new RegisterRequest("anitha@kolar.org", "SecurePassword123!", "Anitha Gowda");
        register.setDistrict("Kolar");
        register.setRole("ROLE_FARMER");
        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode root = objectMapper.readTree(regRes.getResponse().getContentAsString());
        String token = root.path("data").path("token").asText();

        mockMvc.perform(post("/api/v1/recommendations/compare")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topRecommendation.marketName").isNotEmpty());

        assertThat(recommendationLogRepository.count()).isEqualTo(initialCount + 1);
    }

    @Test
    @DisplayName("Quality scan logging handles empty/null defect objects safely and ignores unknown users")
    void testQualityScanLoggingNullSafety() throws Exception {
        long initialQaCount = qualityAssessmentLogRepository.count();

        QualityAnalysisResponseDto dto = new QualityAnalysisResponseDto();
        QualityAnalysisResponseDto.IdentificationDto id = new QualityAnalysisResponseDto.IdentificationDto();
        id.setPredictedVegetable("Tomato");
        id.setConfidence(0.92);
        QualityAnalysisResponseDto.QualityDetailsDto qd = new QualityAnalysisResponseDto.QualityDetailsDto();
        qd.setFreshnessClassification("Fresh Ripe");
        QualityAnalysisResponseDto.GradingDto gr = new QualityAnalysisResponseDto.GradingDto();
        gr.setGrade("Grade A");
        gr.setConfidence(0.89);
        QualityAnalysisResponseDto.DefectDto emptyDefect = new QualityAnalysisResponseDto.DefectDto();
        dto.setIdentification(id);
        dto.setQuality(qd);
        dto.setGrading(gr);
        dto.setDefects(List.of(emptyDefect));

        // Unknown/anonymous email is a safe no-op
        activityLogService.recordQualityAssessment("anonymousUser", dto, "tomato.jpg");
        assertThat(qualityAssessmentLogRepository.count()).isEqualTo(initialQaCount);

        // Registered user creates clean QA log with zero NPE on sparse defect fields
        RegisterRequest register = new RegisterRequest("deepak@hassan.org", "SecurePassword123!", "Deepak Rao");
        register.setDistrict("Hassan");
        register.setRole("ROLE_FARMER");
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated());

        activityLogService.recordQualityAssessment("deepak@hassan.org", dto, "crate.jpg");
        assertThat(qualityAssessmentLogRepository.count()).isEqualTo(initialQaCount + 1);
    }
}
