package com.plantcare.nursery_expert.Controller;

import com.plantcare.nursery_expert.DTO.PlantInventoryDTO;
import com.plantcare.nursery_expert.DTO.response.ApiResponse;
import com.plantcare.nursery_expert.Service.PlantInventoryService;
import com.plantcare.nursery_expert.Service.PlantInventoryServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD REST API for plant inventory.
 *
 * GET    /api/plant-inventory        — list all plants
 * GET    /api/plant-inventory/{id}   — get one plant
 * POST   /api/plant-inventory        — add a plant
 * DELETE /api/plant-inventory/{id}   — remove a plant
 */
@RestController
@RequestMapping("/api/plant-inventory")
public class PlantInventoryController {

    private final PlantInventoryService        plantInventoryService;
    private final PlantInventoryServiceImpl    serviceImpl;

    public PlantInventoryController(PlantInventoryService     plantInventoryService,
                                    PlantInventoryServiceImpl serviceImpl) {
        this.plantInventoryService = plantInventoryService;
        this.serviceImpl           = serviceImpl;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PlantInventoryDTO>>> getAllPlants() {
        List<PlantInventoryDTO> plants = plantInventoryService.getPlants();
        return ResponseEntity.ok(ApiResponse.success("Plant inventory retrieved", plants));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlantInventoryDTO>> getPlantById(@PathVariable Long id) {
        PlantInventoryDTO plant = serviceImpl.getPlantById(id);
        return ResponseEntity.ok(ApiResponse.success("Plant retrieved", plant));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PlantInventoryDTO>> addPlant(
            @RequestBody PlantInventoryDTO dto) {
        PlantInventoryDTO saved = plantInventoryService.insertPlants(dto);
        return ResponseEntity.ok(ApiResponse.success("Plant added to inventory", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePlant(@PathVariable Long id) {
        serviceImpl.deletePlant(id);
        return ResponseEntity.ok(ApiResponse.success("Plant removed from inventory"));
    }
}
