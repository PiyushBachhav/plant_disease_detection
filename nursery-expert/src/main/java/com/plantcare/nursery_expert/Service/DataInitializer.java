package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.Entity.Disease;
import com.plantcare.nursery_expert.Entity.User;
import com.plantcare.nursery_expert.Enum.Role;
import com.plantcare.nursery_expert.Repository.DiseaseRepository;
import com.plantcare.nursery_expert.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds the database at startup with:
 * 1. A default ADMIN user (if none exists)
 * 2. All known diseases + their remedies from RemedyMappingService
 *
 * Design: uses CommandLineRunner so it runs after the app context is fully ready.
 * Each seed is idempotent — safe to run multiple times.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository     userRepository;
    private final DiseaseRepository  diseaseRepository;
    private final PasswordEncoder    passwordEncoder;
    private final RemedyMappingService remedyService;

    public DataInitializer(UserRepository     userRepository,
                           DiseaseRepository  diseaseRepository,
                           PasswordEncoder    passwordEncoder,
                           RemedyMappingService remedyService) {
        this.userRepository  = userRepository;
        this.diseaseRepository = diseaseRepository;
        this.passwordEncoder = passwordEncoder;
        this.remedyService   = remedyService;
    }

    @Override
    public void run(String... args) {
        seedAdminUser();
        seedDiseases();
    }

    private void seedAdminUser() {
        String adminEmail = "admin@nurseryexpert.com";
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .name("System Admin")
                    .email(adminEmail)
                    .password(passwordEncoder.encode("Admin@12345"))
                    .role(Role.ADMIN)
                    .isActive(true)
                    .build();
            userRepository.save(admin);
            log.info("Default admin user created: {} / Admin@12345", adminEmail);
        }
    }

    private void seedDiseases() {
        remedyService.getAllRemedies().forEach((diseaseName, remedy) -> {
            if (!diseaseRepository.existsByName(diseaseName)) {
                Disease disease = Disease.builder()
                        .name(diseaseName)
                        .remedy(remedy)
                        .description("Auto-seeded from PlantVillage disease dataset")
                        .build();
                diseaseRepository.save(disease);
            }
        });
        log.info("Disease table seeded with {} entries", diseaseRepository.count());
    }
}
