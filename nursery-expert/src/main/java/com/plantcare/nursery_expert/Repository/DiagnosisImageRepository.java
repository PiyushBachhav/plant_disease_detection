package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.DiagnosisImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiagnosisImageRepository extends JpaRepository<DiagnosisImage, Long> {

    List<DiagnosisImage> findByDiagnosis_DiagnosisId(Long diagnosisId);
}
