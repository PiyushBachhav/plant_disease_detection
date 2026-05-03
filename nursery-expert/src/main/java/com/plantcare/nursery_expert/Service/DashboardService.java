package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.DTO.response.DashboardSummary;
import com.plantcare.nursery_expert.DTO.response.DiseaseTrend;
import com.plantcare.nursery_expert.Enum.DiagnosisStatus;
import com.plantcare.nursery_expert.Enum.Status;
import com.plantcare.nursery_expert.Repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final DiagnosisRepository    diagnosisRepository;
    private final TreatmentTaskRepository taskRepository;
    private final PlantInvetoryRepository plantRepository;
    private final SectionRepository      sectionRepository;
    private final UserRepository         userRepository;

    public DashboardService(DiagnosisRepository    diagnosisRepository,
                            TreatmentTaskRepository taskRepository,
                            PlantInvetoryRepository plantRepository,
                            SectionRepository      sectionRepository,
                            UserRepository         userRepository) {
        this.diagnosisRepository = diagnosisRepository;
        this.taskRepository      = taskRepository;
        this.plantRepository     = plantRepository;
        this.sectionRepository   = sectionRepository;
        this.userRepository      = userRepository;
    }

    public DashboardSummary getSummary() {
        return DashboardSummary.builder()
                .totalDiagnoses(diagnosisRepository.count())
                .pendingApprovals(diagnosisRepository.countByStatus(DiagnosisStatus.PENDING_REVIEW))
                .approvedDiagnoses(diagnosisRepository.countByStatus(DiagnosisStatus.APPROVED))
                .totalActiveTasks(taskRepository.countByStatus(Status.PENDING)
                                  + taskRepository.countByStatus(Status.IN_PROGRESS))
                .completedTasks(taskRepository.countByStatus(Status.COMPLETED))
                .totalPlants(plantRepository.count())
                .totalSections(sectionRepository.count())
                .totalUsers(userRepository.count())
                .build();
    }

    public List<DiseaseTrend> getDiseaseTrends() {
        List<Object[]> results = diagnosisRepository.findDiseaseOccurrenceCounts();
        return results.stream()
                .map(row -> new DiseaseTrend(
                        (String) row[0],
                        (Long)   row[1],
                        "all-time"))
                .collect(Collectors.toList());
    }

    public List<DiseaseTrend> getMonthlyDiseaseTrends() {
        List<Object[]> results = diagnosisRepository.findMonthlyDiseaseTrends();
        return results.stream()
                .map(row -> new DiseaseTrend(
                        (String) row[0],
                        (Long)   row[2],
                        (String) row[1]))
                .collect(Collectors.toList());
    }
}
