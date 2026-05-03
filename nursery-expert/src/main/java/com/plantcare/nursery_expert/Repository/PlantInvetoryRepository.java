package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.PlantInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlantInvetoryRepository extends JpaRepository<PlantInventory, Long> {
}
