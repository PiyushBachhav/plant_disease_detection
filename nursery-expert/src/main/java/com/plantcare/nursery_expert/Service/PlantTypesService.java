package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.Entity.PlantTypes;
import com.plantcare.nursery_expert.Repository.PlantTypeRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PlantTypesService {

    private final PlantTypeRepository plantTypeRepository;

    public PlantTypesService(PlantTypeRepository plantTypeRepository) {
        this.plantTypeRepository = plantTypeRepository;
    }

    public String getPlantName(Long id) {
        return plantTypeRepository.findById(id)
                .map(PlantTypes::getName)
                .orElse("");
    }

    public String getSpecies(Long id) {
        return plantTypeRepository.findById(id)
                .map(PlantTypes::getSubSpecies)
                .orElse("");
    }

    public Optional<PlantTypes> findById(Long id) {
        return plantTypeRepository.findById(id);
    }
}
