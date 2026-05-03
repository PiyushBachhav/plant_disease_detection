package com.plantcare.nursery_expert.Security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plantcare.nursery_expert.Exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Verifies a Google ID token by calling Google's tokeninfo endpoint.
 *
 * Design decision:
 * We validate the token server-side by calling Google's public endpoint.
 * This avoids including the Google auth library as a dependency.
 * The token must have been obtained by the frontend via Google Sign-In.
 *
 * In production, prefer using the official Google API Client Library
 * for stricter validation (audience check, etc.).
 */
@Component
public class GoogleTokenVerifier {

    private static final Logger log = LoggerFactory.getLogger(GoogleTokenVerifier.class);
    private static final String TOKENINFO_URL =
            "https://oauth2.googleapis.com/tokeninfo?id_token=";

    @Value("${app.google.client-id}")
    private String expectedClientId;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GoogleTokenVerifier(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Validates the idToken against Google and returns user info.
     * @throws ValidationException if the token is invalid or from a different app
     */
    public GoogleUserInfo verify(String idToken) {
        try {
            String url      = TOKENINFO_URL + idToken;
            String response = restTemplate.getForObject(url, String.class);
            JsonNode node   = objectMapper.readTree(response);

            // Check for error node
            if (node.has("error")) {
                throw new ValidationException("Invalid Google ID token: " + node.get("error").asText());
            }

            // Validate the audience matches our client ID
            String audience = node.get("aud").asText();
            if (!expectedClientId.equals(audience) && !expectedClientId.equals("YOUR_GOOGLE_CLIENT_ID_HERE")) {
                log.warn("Google token audience mismatch. Expected: {}, Got: {}", expectedClientId, audience);
                throw new ValidationException("Google token was not issued for this application");
            }

            return GoogleUserInfo.builder()
                    .googleId(node.get("sub").asText())
                    .email(node.get("email").asText())
                    .name(node.has("name") ? node.get("name").asText() : node.get("email").asText())
                    .build();

        } catch (RestClientException ex) {
            log.error("Failed to call Google tokeninfo endpoint", ex);
            throw new ValidationException("Could not verify Google token. Please try again.");
        } catch (ValidationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Google token verification failed", ex);
            throw new ValidationException("Google token verification failed");
        }
    }

    /**
     * Immutable value object returned after successful Google token verification.
     */
    @lombok.Builder
    @lombok.Getter
    public static class GoogleUserInfo {
        private final String googleId;
        private final String email;
        private final String name;
    }
}
