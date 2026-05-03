package com.plantcare.nursery_expert.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

/**
 * General application beans that don't belong in SecurityConfig.
 * Keeping them here avoids circular dependency issues.
 */
@Configuration
public class AppConfig {

    /**
     * RestTemplate used by MlIntegrationService to call FastAPI.
     * A single shared bean is fine for synchronous calls.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * BCrypt with strength 12 — good balance of security and performance.
     * Defined here (not in SecurityConfig) to avoid circular bean dependencies.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
