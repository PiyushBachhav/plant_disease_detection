package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.Sections;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SectionRepository extends JpaRepository<Sections, Long> {

    Optional<Sections> findByName(String name);

    boolean existsByName(String name);
}
