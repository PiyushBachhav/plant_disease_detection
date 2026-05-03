package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.TreatmentPlans;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TreatmentPlanRepository extends JpaRepository<TreatmentPlans, Long> {

    Optional<TreatmentPlans> findByDiagnosis_DiagnosisId(Long diagnosisId);
}
