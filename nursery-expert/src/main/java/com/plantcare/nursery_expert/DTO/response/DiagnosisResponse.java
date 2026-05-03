package com.plantcare.nursery_expert.DTO.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.plantcare.nursery_expert.Enum.DiagnosisStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Full diagnosis response including ML prediction, treatment plan, and images.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DiagnosisResponse {

    private Long            diagnosisId;
    private String          diseaseName;
    private Double          confidenceScore;
    private String          top3Predictions;   // raw JSON string
    private DiagnosisStatus status;
    private LocalDateTime   createdAt;

    // Submitter info
    private Long   detectedByUserId;
    private String detectedByName;

    // Location info
    private Long   plantId;
    private Long   sectionId;
    private String sectionName;

    // Images
    private List<String> imageUrls;

    // Treatment plan (may be null if not yet created)
    private TreatmentPlanResponse treatmentPlan;

    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TreatmentPlanResponse {
        private Long            planId;
        private String          remedyText;
        private String          adminNotes;
        private DiagnosisStatus status;
        private LocalDateTime   createdAt;
        private LocalDateTime   approvedAt;
        private String          approvedByName;
        private List<TaskResponse> tasks;
    }

    @Getter
    @Builder
    public static class TaskResponse {
        private Long          taskId;
        private String        action;
        private String        description;
        private String        status;
        private LocalDateTime scheduledTime;
        private String        assignedToName;
    }
}
