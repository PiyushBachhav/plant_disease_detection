package com.plantcare.nursery_expert.DTO.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Mirrors the JSON response from the FastAPI /predict endpoint:
 * { "prediction": "...", "confidence": 99.99, "top3": [...] }
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MlPredictionResult {

    private String     prediction;
    private Double     confidence;
    private List<Top3> top3;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Top3 {
        private String disease;
        private Double confidence;
    }
}
