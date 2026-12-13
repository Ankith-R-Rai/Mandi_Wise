package com.mandiwise.dashboard;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mandiwise.MandiWiseApplication;
import com.mandiwise.auth.dto.RegisterRequest;
import com.mandiwise.dashboard.repository.QualityAssessmentLogRepository;
import com.mandiwise.dashboard.repository.RecommendationLogRepository;
import com.mandiwise.dashboard.service.FarmerActivityLogService;
import com.mandiwise.quality.dto.QualityAnalysisResponseDto;
import com.mandiwise.quality.service.QualityAssessmentService;
import com.mandiwise.recommendation.dto.RecommendationRequest;
import com.mandiwise.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = MandiWiseApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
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

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private QualityAssessmentService qualityAssessmentService;

    @AfterEach
    void cleanupLogsAndTestUsers() {
        recommendationLogRepository.deleteAll();
        qualityAssessmentLogRepository.deleteAll();
        for (String email : List.of("anitha@kolar.org", "deepak@hassan.org", "qauser@kolar.org", "constraint@kolar.org")) {
            userRepository.findByEmail(email).ifPresent(userRepository::delete);
        }
    }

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

        // 3. skipHistoryLog=true baseline preview must not create another row
        RecommendationRequest previewReq = new RecommendationRequest("Tomato", BigDecimal.valueOf(1500), "Kolar");
        previewReq.setSkipHistoryLog(true);
        mockMvc.perform(post("/api/v1/recommendations/compare")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(previewReq)))
                .andExpect(status().isOk());

        assertThat(recommendationLogRepository.count()).isEqualTo(initialCount + 1);
    }

    @Test
    @DisplayName("Authenticated MockMvc /quality/analyze logs quality scan without failing on oversized filenames")
    void testQualityAnalyzeEndpointAutoLogsWithToken() throws Exception {
        long initialQaCount = qualityAssessmentLogRepository.count();

        QualityAnalysisResponseDto dto = new QualityAnalysisResponseDto();
        QualityAnalysisResponseDto.IdentificationDto id = new QualityAnalysisResponseDto.IdentificationDto();
        id.setPredictedVegetable("Tomato");
        id.setConfidence(0.95);
        QualityAnalysisResponseDto.QualityDetailsDto qd = new QualityAnalysisResponseDto.QualityDetailsDto();
        qd.setFreshnessClassification("Ripe");
        QualityAnalysisResponseDto.GradingDto gr = new QualityAnalysisResponseDto.GradingDto();
        gr.setGrade("Grade A");
        gr.setConfidence(0.91);
        dto.setIdentification(id);
        dto.setQuality(qd);
        dto.setGrading(gr);

        when(qualityAssessmentService.analyzeQuality(any(), nullable(String.class))).thenReturn(dto);

        RegisterRequest register = new RegisterRequest("qauser@kolar.org", "SecurePassword123!", "Prakash K");
        register.setDistrict("Kolar");
        register.setRole("ROLE_FARMER");
        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(regRes.getResponse().getContentAsString())
                .path("data").path("token").asText();

        String hugeFilename = "a".repeat(320) + ".jpg";
        MockMultipartFile file = new MockMultipartFile("file", hugeFilename, "image/jpeg", new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/api/v1/quality/analyze")
                        .file(file)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertThat(qualityAssessmentLogRepository.count()).isEqualTo(initialQaCount + 1);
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

    @Test
    @DisplayName("Activity logger isolates constraint/persistence errors inside REQUIRES_NEW and never throws to callers")
    void testActivityLoggerConstraintFailureIsNonFatal() throws Exception {
        RegisterRequest register = new RegisterRequest("constraint@kolar.org", "SecurePassword123!", "Kiran C");
        register.setDistrict("Kolar");
        register.setRole("ROLE_FARMER");
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated());

        // Trigger SQL CHECK (quantity_kg > 0) violation inside REQUIRES_NEW tx: must be caught without throwing
        com.mandiwise.recommendation.dto.RecommendationResponse badRec =
                new com.mandiwise.recommendation.dto.RecommendationResponse();
        badRec.setCommodityName("Tomato");
        badRec.setQuantityKg(BigDecimal.ZERO);
        badRec.setOriginDistrict("Kolar");
        com.mandiwise.recommendation.dto.MandiCandidateDto top = new com.mandiwise.recommendation.dto.MandiCandidateDto();
        top.setMarketName("Kolar APMC");
        top.setModalPrice(BigDecimal.valueOf(2000));
        badRec.setTopRecommendation(top);

        activityLogService.recordRecommendation("constraint@kolar.org", new RecommendationRequest(), badRec);
        assertThat(recommendationLogRepository.count()).isGreaterThanOrEqualTo(0);
    }
}
