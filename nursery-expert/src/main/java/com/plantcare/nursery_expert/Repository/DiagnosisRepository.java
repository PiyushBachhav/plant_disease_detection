package com.plantcare.nursery_expert.Repository;

import com.plantcare.nursery_expert.Entity.Diagnosis;
import com.plantcare.nursery_expert.Entity.User;
import com.plantcare.nursery_expert.Enum.DiagnosisStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiagnosisRepository extends JpaRepository<Diagnosis, Long> {

    List<Diagnosis> findByDetectedBy(User user);

    List<Diagnosis> findByStatus(DiagnosisStatus status);

    long countByStatus(DiagnosisStatus status);

    /**
     * Returns disease occurrence counts grouped by disease name.
     * Used for the disease trend dashboard.
     */
    @Query("SELECT d.diseaseName, COUNT(d) FROM Diagnosis d " +
           "GROUP BY d.diseaseName ORDER BY COUNT(d) DESC")
    List<Object[]> findDiseaseOccurrenceCounts();

    /**
     * Returns monthly disease counts in format: [diseaseName, year-month, count]
     */
    @Query("SELECT d.diseaseName, " +
           "CONCAT(YEAR(d.createdAt), '-', LPAD(CAST(MONTH(d.createdAt) AS string), 2, '0')), " +
           "COUNT(d) " +
           "FROM Diagnosis d " +
           "GROUP BY d.diseaseName, YEAR(d.createdAt), MONTH(d.createdAt) " +
           "ORDER BY YEAR(d.createdAt) DESC, MONTH(d.createdAt) DESC")
    List<Object[]> findMonthlyDiseaseTrends();
}
