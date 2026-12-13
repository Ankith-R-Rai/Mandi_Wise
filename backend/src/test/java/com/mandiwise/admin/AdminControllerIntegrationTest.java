package com.mandiwise.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mandiwise.MandiWiseApplication;
import com.mandiwise.admin.dto.AdminCommodityRequest;
import com.mandiwise.admin.dto.AdminMarketRequest;
import com.mandiwise.admin.service.AdminAccountSeeder;
import com.mandiwise.auth.dto.LoginRequest;
import com.mandiwise.auth.dto.RegisterRequest;
import com.mandiwise.repository.RoleRepository;
import com.mandiwise.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = MandiWiseApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String getAdminToken() throws Exception {
        AdminAccountSeeder seeder = new AdminAccountSeeder(
                userRepository, roleRepository, passwordEncoder,
                "admin.ctrl@mandiwise.in", "AdminCtrl#2026", "Admin Controller");
        seeder.seedAdminIfConfigured();

        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin.ctrl@mandiwise.in", "AdminCtrl#2026"))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("token").asText();
    }

    private String getFarmerToken() throws Exception {
        RegisterRequest reg = new RegisterRequest("farmer.ctrl@kolar.org", "SecurePassword123!", "Farmer Test");
        reg.setDistrict("Kolar");
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("token").asText();
    }

    @Test
    @DisplayName("Farmer and guest callers are rejected from /api/v1/admin/** endpoints")
    void testAdminEndpointsEnforceRoleAdmin() throws Exception {
        String farmerToken = getFarmerToken();

        mockMvc.perform(get("/api/v1/admin/overview"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(get("/api/v1/admin/overview").header("Authorization", "Bearer " + farmerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/admin/ingestion/sync").header("Authorization", "Bearer " + farmerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Admin can inspect overview, sync canonical data, manage markets/commodities with duplicate 409 guard, and record audit logs")
    void testAdminWorkflowAndAuditLogging() throws Exception {
        String adminToken = getAdminToken();

        // 1. Overview
        mockMvc.perform(get("/api/v1/admin/overview").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalMarketObservations").value(greaterThan(0)))
                .andExpect(jsonPath("$.data.activeMarketsCount").value(greaterThan(0)))
                .andExpect(jsonPath("$.data.activeCommoditiesCount").value(greaterThan(0)))
                .andExpect(jsonPath("$.data.recentBatches").isArray());

        // 2. Manual Canonical Sync (must report real recordsProcessed > 0 even on re-sync)
        mockMvc.perform(post("/api/v1/admin/ingestion/sync").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.recordsProcessed").value(greaterThan(0)));

        // 3. Create Market (with punctuation) + Case-Insensitive Duplicate 409 + List + Toggle Status
        AdminMarketRequest mReq = new AdminMarketRequest();
        mReq.setName("Srinivaspur APMC (Test)");
        mReq.setDistrict("Kolar");
        mReq.setState("Karnataka");

        MvcResult mRes = mockMvc.perform(post("/api/v1/admin/markets")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Srinivaspur APMC (Test)"))
                .andExpect(jsonPath("$.data.normalizedName").value("srinivaspur apmc (test)"))
                .andReturn();
        String marketId = objectMapper.readTree(mRes.getResponse().getContentAsString()).path("data").path("id").asText();

        AdminMarketRequest dupMReq = new AdminMarketRequest();
        dupMReq.setName("  srinivaspur apmc (test) ");
        dupMReq.setDistrict("kolar");
        dupMReq.setState("karnataka");

        mockMvc.perform(post("/api/v1/admin/markets")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dupMReq)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/admin/markets").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))));

        mockMvc.perform(patch("/api/v1/admin/markets/" + marketId + "/status")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));

        // 4. Create Commodity (multi-word preserved normalizedName) + Duplicate 409 + List + Toggle Status
        AdminCommodityRequest cReq = new AdminCommodityRequest();
        cReq.setName("Green Garlic");
        cReq.setKannadaName("Bellulli");
        cReq.setCategory("Spices");

        MvcResult cRes = mockMvc.perform(post("/api/v1/admin/commodities")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Green Garlic"))
                .andExpect(jsonPath("$.data.normalizedName").value("green garlic"))
                .andReturn();
        String commId = objectMapper.readTree(cRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/admin/commodities")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cReq)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/admin/commodities").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))));

        mockMvc.perform(patch("/api/v1/admin/commodities/" + commId + "/status")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));

        // 5. Verify audit logs recorded
        mockMvc.perform(get("/api/v1/admin/overview").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recentAuditLogs", hasSize(greaterThanOrEqualTo(5))))
                .andExpect(jsonPath("$.data.recentAuditLogs[0].actionType").value("TOGGLE_COMMODITY"));
    }
}
