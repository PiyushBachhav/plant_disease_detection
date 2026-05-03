package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.DTO.TreatmentTaskDTO;
import com.plantcare.nursery_expert.Entity.TreatmentTask;
import com.plantcare.nursery_expert.Entity.User;
import com.plantcare.nursery_expert.Enum.Role;
import com.plantcare.nursery_expert.Enum.Status;
import com.plantcare.nursery_expert.Exception.ResourceNotFoundException;
import com.plantcare.nursery_expert.Repository.TreatmentTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TreatmentTaskService {

    private final TreatmentTaskRepository taskRepository;

    public TreatmentTaskService(TreatmentTaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TreatmentTaskDTO> getTasks(User currentUser) {
        List<TreatmentTask> tasks;
        if (currentUser.getRole() == Role.ADMIN) {
            tasks = taskRepository.findAll();
        } else {
            tasks = taskRepository.findByAssignedTo(currentUser);
        }
        return tasks.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public TreatmentTaskDTO updateStatus(Long taskId, Status status) {
        TreatmentTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("TreatmentTask", "id", taskId));
        task.setStatus(status);
        return toDTO(taskRepository.save(task));
    }

    private TreatmentTaskDTO toDTO(TreatmentTask t) {
        return TreatmentTaskDTO.builder()
                .taskId(t.getTaskId())
                .action(t.getAction())
                .description(t.getDescription())
                .status(t.getStatus().name())
                .scheduledTime(t.getScheduledTime())
                .assignedToName(t.getAssignedTo() != null ? t.getAssignedTo().getName() : null)
                .diagnosisId(t.getTreatmentPlan() != null && t.getTreatmentPlan().getDiagnosis() != null
                        ? t.getTreatmentPlan().getDiagnosis().getDiagnosisId() : null)
                .diseaseName(t.getTreatmentPlan() != null && t.getTreatmentPlan().getDiagnosis() != null
                        ? t.getTreatmentPlan().getDiagnosis().getDiseaseName() : null)
                .sectionName(t.getTreatmentPlan() != null && t.getTreatmentPlan().getDiagnosis() != null
                        && t.getTreatmentPlan().getDiagnosis().getSections() != null
                        ? t.getTreatmentPlan().getDiagnosis().getSections().getName() : null)
                .build();
    }
}
