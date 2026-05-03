package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.PlantTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlantTypeRepository extends JpaRepository<PlantTypes, Long> {
    java.util.Optional<PlantTypes> findByNameAndSubSpecies(String name, String subSpecies);
    java.util.Optional<PlantTypes> findByName(String name);
}
