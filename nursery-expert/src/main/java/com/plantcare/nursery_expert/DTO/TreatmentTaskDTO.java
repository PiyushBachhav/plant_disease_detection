package com.plantcare.nursery_expert.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreatmentTaskDTO {
    private Long taskId;
    private String action;
    private String description;
    private String status;
    private LocalDateTime scheduledTime;
    private String assignedToName;
    private Long diagnosisId;
    private String diseaseName;
    private String sectionName;
}
