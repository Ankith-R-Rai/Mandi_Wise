package com.mandiwise.admin.service;

import com.mandiwise.entity.AccountStatus;
import com.mandiwise.entity.Role;
import com.mandiwise.entity.User;
import com.mandiwise.repository.RoleRepository;
import com.mandiwise.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AdminAccountSeeder {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountSeeder.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminFullName;

    public AdminAccountSeeder(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Value("${mandiwise.admin.email:}") String adminEmail,
            @Value("${mandiwise.admin.password:}") String adminPassword,
            @Value("${mandiwise.admin.full-name:MandiWise Admin}") String adminFullName) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminFullName = adminFullName;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(0)
    @Transactional
    public void onApplicationReady() {
        seedAdminIfConfigured();
    }

    @Transactional
    public void seedAdminIfConfigured() {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            log.debug("MANDIWISE_ADMIN_EMAIL / MANDIWISE_ADMIN_PASSWORD not configured; skipping admin account bootstrap.");
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN", "System administrator role")));

        User adminUser = userRepository.findByEmail(normalizedEmail).orElse(null);
        if (adminUser == null) {
            adminUser = new User();
            adminUser.setEmail(normalizedEmail);
            adminUser.setPasswordHash(passwordEncoder.encode(adminPassword));
            adminUser.setFullName((adminFullName != null && !adminFullName.isBlank()) ? adminFullName.trim() : "MandiWise Admin");
            adminUser.setAccountStatus(AccountStatus.ACTIVE);
            adminUser.setEmailVerified(true);
            adminUser.addRole(adminRole);
            userRepository.save(adminUser);
            log.info("Bootstrapped configured administrator account: {}", normalizedEmail);
        } else if (adminUser.getRoles().stream().noneMatch(r -> "ROLE_ADMIN".equals(r.getName()))) {
            adminUser.addRole(adminRole);
            userRepository.save(adminUser);
            log.info("Granted ROLE_ADMIN to configured administrator account: {}", normalizedEmail);
        }
    }
}
