package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.Disease;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DiseaseRepository extends JpaRepository<Disease, Long> {

    Optional<Disease> findByName(String name);

    boolean existsByName(String name);
}
