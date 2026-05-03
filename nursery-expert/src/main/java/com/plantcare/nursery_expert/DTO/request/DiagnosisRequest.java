package com.plantcare.nursery_expert.DTO.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DiagnosisRequest {

    @NotNull(message = "Plant ID is required")
    private Long plantId;

    @NotNull(message = "Section ID is required")
    private Long sectionId;

    // Note: the image file itself is a MultipartFile in the controller
    // and is not part of this DTO. It's received separately via @RequestPart.
}
