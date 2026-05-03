package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.DTO.PlantInventoryDTO;
import com.plantcare.nursery_expert.Entity.PlantInventory;
import com.plantcare.nursery_expert.Exception.ResourceNotFoundException;
import com.plantcare.nursery_expert.Mappings.PlantInventoryMapper;
import com.plantcare.nursery_expert.Repository.PlantInvetoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PlantInventoryServiceImpl implements PlantInventoryService {

    private static final Logger log = LoggerFactory.getLogger(PlantInventoryServiceImpl.class);

    private final PlantInvetoryRepository plantInvetoryRepository;

    private final com.plantcare.nursery_expert.Repository.PlantTypeRepository plantTypeRepository;
    private final com.plantcare.nursery_expert.Repository.SectionRepository sectionRepository;

    public PlantInventoryServiceImpl(PlantInvetoryRepository plantInvetoryRepository,
                                     com.plantcare.nursery_expert.Repository.PlantTypeRepository plantTypeRepository,
                                     com.plantcare.nursery_expert.Repository.SectionRepository sectionRepository) {
        this.plantInvetoryRepository = plantInvetoryRepository;
        this.plantTypeRepository = plantTypeRepository;
        this.sectionRepository = sectionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlantInventoryDTO> getPlants() {
        return plantInvetoryRepository.findAll().stream()
                .map(PlantInventoryMapper::mapToPlantInventory)
                .collect(Collectors.toList());
    }

    @Override
    public PlantInventoryDTO insertPlants(PlantInventoryDTO dto) {
        PlantInventory entity = new PlantInventory();
        entity.setAgeInDays(dto.getAgeInDays());
        entity.setQuantity(dto.getQuantity());
        entity.setArrivalDate(LocalDateTime.now());
        
        if (dto.getName() != null && !dto.getName().isEmpty()) {
            String species = dto.getSpecies() == null ? "" : dto.getSpecies();
            com.plantcare.nursery_expert.Entity.PlantTypes type = plantTypeRepository.findByNameAndSubSpecies(dto.getName(), species)
                    .orElseGet(() -> {
                        com.plantcare.nursery_expert.Entity.PlantTypes newType = new com.plantcare.nursery_expert.Entity.PlantTypes();
                        newType.setName(dto.getName());
                        newType.setSubSpecies(species);
                        return plantTypeRepository.save(newType);
                    });
            entity.setPlantType(type);
        }

        if (dto.getSectionName() != null && !dto.getSectionName().isEmpty()) {
            sectionRepository.findByName(dto.getSectionName()).ifPresent(entity::setSections);
        }

        PlantInventory saved = plantInvetoryRepository.save(entity);
        log.info("PlantInventory created: id={}", saved.getPlantId());
        return PlantInventoryMapper.mapToPlantInventory(saved);
    }

    public PlantInventoryDTO getPlantById(Long id) {
        PlantInventory entity = plantInvetoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PlantInventory", "id", id));
        return PlantInventoryMapper.mapToPlantInventory(entity);
    }

    public void deletePlant(Long id) {
        if (!plantInvetoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("PlantInventory", "id", id);
        }
        plantInvetoryRepository.deleteById(id);
        log.info("PlantInventory deleted: id={}", id);
    }
}
