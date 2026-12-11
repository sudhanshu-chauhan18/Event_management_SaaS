package com.addon.eventplatform.admin;

import com.addon.eventplatform.organization.Organization;
import com.addon.eventplatform.organization.OrganizationRepository;
import com.addon.eventplatform.organization.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a single platform-admin account on startup if one does not already exist
 * (Module 10, bonus). Credentials come from {@code app.admin.email/password} (see
 * application.properties), so the deployment can override them. Idempotent: it
 * never creates a second admin and never changes an existing one.
 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminSeeder(OrganizationRepository organizationRepository,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.admin.email}") String adminEmail,
                       @Value("${app.admin.password}") String adminPassword) {
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        String email = adminEmail.trim().toLowerCase();
        if (organizationRepository.existsByEmailIgnoreCase(email)) {
            return; // already seeded
        }
        Organization admin = new Organization();
        admin.setName("Platform Admin");
        admin.setEmail(email);
        admin.setPhone("0000000000");
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        organizationRepository.save(admin);
        log.info("Seeded platform admin account: {}", email);
    }
}
