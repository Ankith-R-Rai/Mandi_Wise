package com.mandiwise.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mandiwise.MandiWiseApplication;
import com.mandiwise.admin.entity.AuditLog;
import com.mandiwise.admin.repository.AuditLogRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = MandiWiseApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminAuthHardeningTest {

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

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    @DisplayName("Public signup ignores ROLE_ADMIN and always provisions ROLE_FARMER")
    void testPublicRegisterCannotSelfAssignAdminRole() throws Exception {
        RegisterRequest req = new RegisterRequest("attacker@kolar.org", "SecurePassword123!", "Attacker");
        req.setDistrict("Kolar");
        req.setRole("ROLE_ADMIN");

        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.roles", hasItem("ROLE_FARMER")))
                .andExpect(jsonPath("$.data.roles", not(hasItem("ROLE_ADMIN"))))
                .andReturn();

        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        assertThat(root.path("data").path("roles").toString()).contains("ROLE_FARMER");
    }

    @Test
    @DisplayName("AdminAccountSeeder skips cleanly when credentials are blank and seeds ROLE_ADMIN when configured")
    void testAdminAccountSeederAndLogin() throws Exception {
        // 1. Blank config skips safely
        AdminAccountSeeder blankSeeder = new AdminAccountSeeder(
                userRepository, roleRepository, passwordEncoder, "", "", "Admin");
        blankSeeder.seedAdminIfConfigured();

        // 2. Configured seeder provisions ROLE_ADMIN idempotently
        AdminAccountSeeder configuredSeeder = new AdminAccountSeeder(
                userRepository, roleRepository, passwordEncoder,
                "seeded.admin@mandiwise.in", "AdminPass#2026!", "MandiWise Admin");
        configuredSeeder.seedAdminIfConfigured();
        configuredSeeder.seedAdminIfConfigured();

        LoginRequest loginReq = new LoginRequest("seeded.admin@mandiwise.in", "AdminPass#2026!");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles", hasItem("ROLE_ADMIN")));

        // 3. AuditLog entity & repository persist cleanly
        AuditLog log = new AuditLog();
        log.setActorEmail("seeded.admin@mandiwise.in");
        log.setActionType("ADMIN_BOOT");
        log.setTargetEntity("SYSTEM");
        log.setSummary("Verified audit log persistence");
        auditLogRepository.saveAndFlush(log);
        assertThat(auditLogRepository.findTop20ByOrderByCreatedAtDesc()).isNotEmpty();
    }
}
