package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.Batches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BatchRepository extends JpaRepository<Batches, Long> {
}
