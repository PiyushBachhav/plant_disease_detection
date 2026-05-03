package com.plantcare.nursery_expert.Mappings;

import com.plantcare.nursery_expert.DTO.PlantInventoryDTO;
import com.plantcare.nursery_expert.Entity.PlantInventory;

/**
 * Static mapper for PlantInventory entity ↔ DTO conversion.
 *
 * Fix: removed the broken @Autowired static field injection.
 * Plant type name/species are read directly from the entity relationship.
 */
public class PlantInventoryMapper {

    private PlantInventoryMapper() { /* utility class */ }

    public static PlantInventoryDTO mapToPlantInventory(PlantInventory p) {
        String name    = p.getPlantType() != null ? p.getPlantType().getName() : null;
        String species = p.getPlantType() != null ? p.getPlantType().getSubSpecies() : null;
        String section = p.getSections()  != null ? p.getSections().getName()  : null;

        return new PlantInventoryDTO(
                p.getPlantId(),
                name,
                species,
                p.getAgeInDays(),
                p.getArrivalDate(),
                section,
                p.getQuantity()
        );
    }

    public static PlantInventory mapToEntity(PlantInventoryDTO dto) {
        PlantInventory entity = new PlantInventory();
        entity.setAgeInDays(dto.getAgeInDays());
        entity.setQuantity(dto.getQuantity());
        entity.setArrivalDate(dto.getArrivalDate());
        return entity;
    }
}
