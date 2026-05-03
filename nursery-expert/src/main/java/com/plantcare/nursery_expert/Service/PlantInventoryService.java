package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.DTO.PlantInventoryDTO;

import java.util.List;

public interface PlantInventoryService {
    List<PlantInventoryDTO> getPlants();
    PlantInventoryDTO insertPlants(PlantInventoryDTO plantInventoryDTO);
}
