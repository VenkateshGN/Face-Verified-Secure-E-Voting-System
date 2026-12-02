package com.votesystem.config;

import com.votesystem.model.*;
import com.votesystem.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminRepository adminRepo;
    private final PositionRepository positionRepo;
    private final CandidateRepository candidateRepo;
    private final VoterRepository voterRepo;
    private final ElectionSettingRepository electionRepo;
    private final PasswordEncoder passwordEncoder;
    private final TenantConfig tenantConfig;

    public DataInitializer(AdminRepository adminRepo, PositionRepository positionRepo,
                           CandidateRepository candidateRepo, VoterRepository voterRepo,
                           ElectionSettingRepository electionRepo, PasswordEncoder passwordEncoder,
                           TenantConfig tenantConfig) {
        this.adminRepo = adminRepo;
        this.positionRepo = positionRepo;
        this.candidateRepo = candidateRepo;
        this.voterRepo = voterRepo;
        this.electionRepo = electionRepo;
        this.passwordEncoder = passwordEncoder;
        this.tenantConfig = tenantConfig;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Checking database initialization (tenantMode={}, org={})...",
                tenantConfig.isDedicatedOrgMode() ? "DEDICATED_POD" : "MULTI_ORG",
                tenantConfig.getTenantOrganization());

        // 1. Election Setting
        String defaultOrgName = tenantConfig.isDedicatedOrgMode()
                ? tenantConfig.getTenantOrganization()
                : "E-Voting Platform";
        String defaultOrgType = tenantConfig.isDedicatedOrgMode()
                ? tenantConfig.getTenantType()
                : "GENERAL";
        String defaultElectionTitle = tenantConfig.isDedicatedOrgMode()
                ? tenantConfig.getTenantElectionTitle()
                : "Secure Digital Election";

        if (electionRepo.count() == 0) {
            ElectionSetting setting = new ElectionSetting(defaultOrgName, defaultOrgType, defaultElectionTitle, "ACTIVE");
            setting.setElectionSubtitle("Biometric & Cryptographic Voting Portal");
            setting.setVoterIdLabel("Voter / Member ID");
            setting.setSymbolLabel("Emblem / Badge");
            setting.setEmergencyKey("VOTE2026");
            electionRepo.save(setting);
            log.info("Default election settings created for organization: {}", defaultOrgName);
        } else {
            ElectionSetting s = electionRepo.findAll().get(0);
            boolean changed = false;
            if (s.getOrganizationName() == null || s.getOrganizationName().isBlank()) {
                s.setOrganizationName(defaultOrgName);
                changed = true;
            }
            if (s.getOrganizationType() == null || s.getOrganizationType().isBlank()) {
                s.setOrganizationType(defaultOrgType);
                changed = true;
            }
            if (s.getElectionSubtitle() == null) {
                s.setElectionSubtitle("Biometric & Cryptographic Voting Portal");
                changed = true;
            }
            if (s.getVoterIdLabel() == null) {
                s.setVoterIdLabel("Voter / Member ID");
                changed = true;
            }
            if (s.getSymbolLabel() == null) {
                s.setSymbolLabel("Emblem / Badge");
                changed = true;
            }
            if (changed) {
                electionRepo.save(s);
            }
        }

        // 2. Admin Users (Super Admin and Dedicated Organization Admins)
        if (!adminRepo.existsByUsername("Venkatesh")) {
            Admin admin = new Admin();
            admin.setUsername("Venkatesh");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setFirstname("Platform");
            admin.setLastname("Super Admin");
            admin.setPhoto("admin.jpg");
            admin.setRole("SUPER_ADMIN");
            admin.setOrganization("ALL");
            admin.setOrganizerTitle("System Super Administrator");
            admin.setCreatedOn(LocalDate.now());
            adminRepo.save(admin);
            log.info("Default super admin created: Username: Venkatesh | Password: password");
        }

        // Dedicated Organization Admin from environment (when running per-org container/pod)
        if (tenantConfig.isDedicatedOrgMode()
                && !tenantConfig.getTenantAdminUsername().isBlank()
                && !tenantConfig.getTenantAdminPassword().isBlank()
                && !adminRepo.existsByUsername(tenantConfig.getTenantAdminUsername())) {
            Admin orgAdmin = new Admin();
            orgAdmin.setUsername(tenantConfig.getTenantAdminUsername());
            orgAdmin.setPassword(passwordEncoder.encode(tenantConfig.getTenantAdminPassword()));
            orgAdmin.setFirstname(tenantConfig.getTenantOrganization());
            orgAdmin.setLastname("Admin");
            orgAdmin.setPhoto("admin.jpg");
            orgAdmin.setRole("ORG_ADMIN");
            orgAdmin.setOrganization(tenantConfig.getTenantOrganization());
            orgAdmin.setOrganizerTitle(tenantConfig.getTenantOrganization() + " Election Organizer");
            orgAdmin.setCreatedOn(LocalDate.now());
            adminRepo.save(orgAdmin);
            log.info("Dedicated pod ORG_ADMIN created for '{}': Username: {}",
                    tenantConfig.getTenantOrganization(), tenantConfig.getTenantAdminUsername());
        }

        // Migrate any existing admins with missing roles
        for (Admin a : adminRepo.findAll()) {
            if (a.getRole() == null || a.getRole().isBlank()) {
                if ("Venkatesh".equalsIgnoreCase(a.getUsername())) {
                    a.setRole("SUPER_ADMIN");
                    a.setOrganization("ALL");
                    a.setOrganizerTitle("System Super Administrator");
                } else {
                    a.setRole("ORG_ADMIN");
                    if (a.getOrganization() == null || a.getOrganization().isBlank()) {
                        a.setOrganization("General");
                    }
                }
                adminRepo.save(a);
            }
        }

        // 3. Dedicated Pod starter positions (when running per-org container/pod)
        if (tenantConfig.isDedicatedOrgMode()) {
            if (positionRepo.count() == 0) {
                String org = tenantConfig.getTenantOrganization();
                String scope = "SCHOOL_COLLEGE".equalsIgnoreCase(tenantConfig.getTenantType()) ? "STUDENT" : "OFFICE_ORGANIZATION";
                Position p1 = new Position("SCHOOL_COLLEGE".equalsIgnoreCase(tenantConfig.getTenantType())
                        ? "Student Council President"
                        : "Executive Chairperson", 1, 1, scope, "ALL", org);
                Position p2 = new Position("SCHOOL_COLLEGE".equalsIgnoreCase(tenantConfig.getTenantType())
                        ? "Cultural & Sports Secretary"
                        : "Board Secretary", 1, 2, scope, "ALL", org);
                positionRepo.save(p1);
                positionRepo.save(p2);
                log.info("Dedicated pod starter positions created for organization: {}", org);
            }
            log.info("System initialization complete (dedicated pod for {}).", tenantConfig.getTenantOrganization());
            return;
        }

        // 4. Multi-org mode starts clean: positions, candidates, and voters are managed via Admin portal or AI Copilot.
        log.info("System initialization complete.");
    }
}
