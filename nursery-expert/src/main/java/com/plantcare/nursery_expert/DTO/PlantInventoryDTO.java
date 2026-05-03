package com.plantcare.nursery_expert.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlantInventoryDTO {
    private Long plantId;
    private String name;
    private String species;
    private Integer ageInDays;
    private LocalDateTime arrivalDate;
    private String sectionName;
    private Integer quantity;


}
