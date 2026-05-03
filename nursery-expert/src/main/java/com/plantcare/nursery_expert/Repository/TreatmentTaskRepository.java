package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.TreatmentTask;
import com.plantcare.nursery_expert.Entity.User;
import com.plantcare.nursery_expert.Enum.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TreatmentTaskRepository extends JpaRepository<TreatmentTask, Long> {

    List<TreatmentTask> findByAssignedTo(User user);

    List<TreatmentTask> findByStatus(Status status);

    long countByStatus(Status status);
}
