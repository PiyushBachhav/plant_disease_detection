package com.plantcare.nursery_expert.DTO.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiseaseTrend {
    private String diseaseName;
    private long   count;
    private String period;   // e.g. "2025-04", "2025-W15"
}
