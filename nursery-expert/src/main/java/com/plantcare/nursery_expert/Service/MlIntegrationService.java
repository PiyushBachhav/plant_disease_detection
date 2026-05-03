package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.DTO.response.MlPredictionResult;
import com.plantcare.nursery_expert.Exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Calls the FastAPI ML model at /predict with the uploaded image.
 * Sends as multipart/form-data to match FastAPI's UploadFile signature.
 */
@Service
public class MlIntegrationService {

    private static final Logger log = LoggerFactory.getLogger(MlIntegrationService.class);

    private final RestTemplate restTemplate;

    @Value("${app.ml.url}")
    private String mlUrl;

    public MlIntegrationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public MlPredictionResult predict(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(bytes) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg";
                }
            });

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
            log.debug("Calling ML model at {} for file: {}", mlUrl, file.getOriginalFilename());

            ResponseEntity<MlPredictionResult> response =
                    restTemplate.postForEntity(mlUrl, request, MlPredictionResult.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new ValidationException("ML model returned an error. Please try again.");
            }

            log.info("ML prediction: {} ({}%)", response.getBody().getPrediction(), response.getBody().getConfidence());
            return response.getBody();

        } catch (IOException ex) {
            throw new ValidationException("Failed to process the uploaded image file");
        } catch (ResourceAccessException ex) {
            log.error("ML service unreachable at {}", mlUrl, ex);
            throw new ValidationException("The AI model service is currently unavailable. Ensure FastAPI is running at " + mlUrl);
        } catch (ValidationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error calling ML service", ex);
            throw new ValidationException("An error occurred while processing the image");
        }
    }
}
