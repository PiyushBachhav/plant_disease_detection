package com.plantcare.nursery_expert.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plantcare.nursery_expert.DTO.request.ApproveRequest;
import com.plantcare.nursery_expert.DTO.request.AssignTaskRequest;
import com.plantcare.nursery_expert.DTO.response.DiagnosisResponse;
import com.plantcare.nursery_expert.DTO.response.MlPredictionResult;
import com.plantcare.nursery_expert.Entity.*;
import com.plantcare.nursery_expert.Enum.DiagnosisStatus;
import com.plantcare.nursery_expert.Enum.Role;
import com.plantcare.nursery_expert.Enum.Status;
import com.plantcare.nursery_expert.Exception.ResourceNotFoundException;
import com.plantcare.nursery_expert.Exception.UnauthorizedException;
import com.plantcare.nursery_expert.Exception.ValidationException;
import com.plantcare.nursery_expert.Repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Core business logic for the diagnosis workflow.
 *
 * Workflow:
 * 1. Worker uploads image + plant/section IDs
 * 2. Image saved to local filesystem
 * 3. Image sent to FastAPI ML model
 * 4. Prediction parsed, Disease looked up or created
 * 5. Remedy auto-generated from RemedyMappingService
 * 6. Diagnosis + TreatmentPlan saved
 * 7. Admin reviews → approves/rejects
 * 8. Admin assigns tasks to workers
 */
@Service
@Transactional
public class DiagnosisService {

    private static final Logger log = LoggerFactory.getLogger(DiagnosisService.class);

    private final DiagnosisRepository     diagnosisRepository;
    private final DiagnosisImageRepository imageRepository;
    private final DiseaseRepository       diseaseRepository;
    private final TreatmentPlanRepository planRepository;
    private final TreatmentTaskRepository taskRepository;
    private final PlantInvetoryRepository plantInventoryRepository;
    private final SectionRepository       sectionRepository;
    private final UserRepository          userRepository;
    private final MlIntegrationService    mlService;
    private final RemedyMappingService    remedyService;
    private final ObjectMapper            objectMapper = new ObjectMapper();

    @Value("${app.upload.dir}")
    private String uploadDir;

    public DiagnosisService(DiagnosisRepository     diagnosisRepository,
                            DiagnosisImageRepository imageRepository,
                            DiseaseRepository       diseaseRepository,
                            TreatmentPlanRepository planRepository,
                            TreatmentTaskRepository taskRepository,
                            PlantInvetoryRepository plantInventoryRepository,
                            SectionRepository       sectionRepository,
                            UserRepository          userRepository,
                            MlIntegrationService    mlService,
                            RemedyMappingService    remedyService) {
        this.diagnosisRepository    = diagnosisRepository;
        this.imageRepository        = imageRepository;
        this.diseaseRepository      = diseaseRepository;
        this.planRepository         = planRepository;
        this.taskRepository         = taskRepository;
        this.plantInventoryRepository = plantInventoryRepository;
        this.sectionRepository      = sectionRepository;
        this.userRepository         = userRepository;
        this.mlService              = mlService;
        this.remedyService          = remedyService;
    }

    // ── Create Diagnosis ───────────────────────────────────────

    /**
     * Full diagnosis workflow: save image → call ML → lookup disease →
     * auto-generate remedy → save everything.
     */
    public DiagnosisResponse createDiagnosis(MultipartFile file,
                                              Long plantId,
                                              Long sectionId,
                                              User currentUser) {

        // 1. Validate file type
        validateImageFile(file);

        // 2. Fetch referenced entities
        PlantInventory plant   = plantInventoryRepository.findById(plantId)
                .orElseThrow(() -> new ResourceNotFoundException("PlantInventory", "id", plantId));
        Sections section       = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section", "id", sectionId));

        // 3. Save image to filesystem
        String imageUrl = saveImageToFileSystem(file);
        log.info("Image saved: {}", imageUrl);

        // 4. Call ML model
        MlPredictionResult prediction = mlService.predict(file);
        log.info("ML prediction: {} ({} confidence)", prediction.getPrediction(), prediction.getConfidence());

        // 5. Lookup or create Disease entry
        Disease disease = diseaseRepository.findByName(prediction.getPrediction())
                .orElseGet(() -> {
                    String remedy = remedyService.getRemedy(prediction.getPrediction());
                    return diseaseRepository.save(Disease.builder()
                            .name(prediction.getPrediction())
                            .description("Auto-created from ML prediction")
                            .remedy(remedy)
                            .build());
                });

        // 6. Serialize top3 predictions to JSON
        String top3Json = serializeTop3(prediction.getTop3());

        // 7. Save Diagnosis
        Diagnosis diagnosis = Diagnosis.builder()
                .diseaseName(prediction.getPrediction())
                .confidenceScore(prediction.getConfidence())
                .top3Predictions(top3Json)
                .status(DiagnosisStatus.PENDING_REVIEW)
                .plantInventory(plant)
                .sections(section)
                .detectedBy(currentUser)
                .disease(disease)
                .build();
        diagnosis = diagnosisRepository.save(diagnosis);

        // 8. Save image record
        DiagnosisImage imageRecord = DiagnosisImage.builder()
                .imageUrl(imageUrl)
                .originalFilename(file.getOriginalFilename())
                .diagnosis(diagnosis)
                .build();
        imageRepository.save(imageRecord);

        // 9. Auto-generate TreatmentPlan with remedy from mapping
        String remedyText = remedyService.getRemedy(prediction.getPrediction());
        TreatmentPlans plan = TreatmentPlans.builder()
                .remedyText(remedyText)
                .status(DiagnosisStatus.PENDING_REVIEW)
                .diagnosis(diagnosis)
                .build();
        planRepository.save(plan);

        log.info("Diagnosis created: id={}, disease={}", diagnosis.getDiagnosisId(), disease.getName());
        return toResponse(diagnosis);
    }

    // ── Get Diagnoses ──────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<DiagnosisResponse> getAllDiagnoses(User currentUser) {
        List<Diagnosis> diagnoses = currentUser.getRole() == Role.ADMIN
                ? diagnosisRepository.findAll()
                : diagnosisRepository.findByDetectedBy(currentUser);
        return diagnoses.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DiagnosisResponse getDiagnosisById(Long id, User currentUser) {
        Diagnosis diagnosis = diagnosisRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis", "id", id));

        // Workers can only view their own diagnoses
        if (currentUser.getRole() != Role.ADMIN &&
            !diagnosis.getDetectedBy().getUserId().equals(currentUser.getUserId())) {
            throw new UnauthorizedException("You are not allowed to view this diagnosis");
        }
        return toResponse(diagnosis);
    }

    // ── Admin Actions ──────────────────────────────────────────

    public DiagnosisResponse approveDiagnosis(Long diagnosisId,
                                               ApproveRequest request,
                                               User admin) {
        Diagnosis diagnosis = diagnosisRepository.findById(diagnosisId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis", "id", diagnosisId));

        TreatmentPlans plan = planRepository.findByDiagnosis_DiagnosisId(diagnosisId)
                .orElseThrow(() -> new ResourceNotFoundException("TreatmentPlan for diagnosis", "id", diagnosisId));

        // Update plan with admin's decision
        if (request.isReject()) {
            plan.setStatus(DiagnosisStatus.REJECTED);
            diagnosis.setStatus(DiagnosisStatus.REJECTED);
        } else {
            plan.setStatus(DiagnosisStatus.APPROVED);
            diagnosis.setStatus(DiagnosisStatus.APPROVED);
            plan.setApprovedBy(admin);
            plan.setApprovedAt(LocalDateTime.now());
        }

        // Allow admin to override the auto-generated remedy
        if (request.getEditedRemedy() != null && !request.getEditedRemedy().isBlank()) {
            plan.setRemedyText(request.getEditedRemedy());
        }
        if (request.getAdminNotes() != null) {
            plan.setAdminNotes(request.getAdminNotes());
        }

        planRepository.save(plan);
        diagnosisRepository.save(diagnosis);

        log.info("Diagnosis {} {} by admin {}", diagnosisId,
                 request.isReject() ? "REJECTED" : "APPROVED", admin.getEmail());
        return toResponse(diagnosis);
    }

    public DiagnosisResponse assignTask(Long diagnosisId,
                                         AssignTaskRequest request,
                                         User admin) {
        Diagnosis diagnosis = diagnosisRepository.findById(diagnosisId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis", "id", diagnosisId));

        if (diagnosis.getStatus() != DiagnosisStatus.APPROVED) {
            throw new ValidationException("Cannot assign tasks to a diagnosis that has not been approved");
        }

        TreatmentPlans plan = planRepository.findByDiagnosis_DiagnosisId(diagnosisId)
                .orElseThrow(() -> new ResourceNotFoundException("TreatmentPlan", "diagnosisId", diagnosisId));

        User worker = userRepository.findById(request.getWorkerId())
                .orElseThrow(() -> new ResourceNotFoundException("User (worker)", "id", request.getWorkerId()));

        TreatmentTask task = TreatmentTask.builder()
                .action(request.getAction())
                .description(request.getDescription())
                .scheduledTime(request.getScheduledTime())
                .assignedTo(worker)
                .treatmentPlan(plan)
                .status(Status.PENDING)
                .build();
        taskRepository.save(task);

        log.info("Task assigned: diagnosis={}, worker={}, action={}",
                 diagnosisId, worker.getEmail(), request.getAction());
        return toResponse(diagnosis);
    }

    // ── Private helpers ────────────────────────────────────────

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("Image file is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ValidationException("Only image files are allowed (jpg, png, webp, etc.)");
        }
        if (file.getSize() > 10L * 1024 * 1024) {
            throw new ValidationException("Image file must be smaller than 10MB");
        }
    }

    private String saveImageToFileSystem(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String fileName  = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path   targetPath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return "/files/" + fileName;
        } catch (IOException ex) {
            log.error("Failed to save image file", ex);
            throw new ValidationException("Failed to save uploaded image");
        }
    }

    private String serializeTop3(List<MlPredictionResult.Top3> top3) {
        try {
            return objectMapper.writeValueAsString(top3);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    // ── Response mapping ───────────────────────────────────────

    private DiagnosisResponse toResponse(Diagnosis d) {
        List<String> imageUrls = new ArrayList<>();
        if (d.getImages() != null) {
            imageUrls = d.getImages().stream()
                    .map(DiagnosisImage::getImageUrl)
                    .collect(Collectors.toList());
        }

        DiagnosisResponse.TreatmentPlanResponse planResponse = null;
        TreatmentPlans plan = d.getTreatmentPlan();
        if (plan != null) {
            List<DiagnosisResponse.TaskResponse> taskResponses = new ArrayList<>();
            if (plan.getTasks() != null) {
                taskResponses = plan.getTasks().stream()
                        .map(t -> DiagnosisResponse.TaskResponse.builder()
                                .taskId(t.getTaskId())
                                .action(t.getAction())
                                .description(t.getDescription())
                                .status(t.getStatus().name())
                                .scheduledTime(t.getScheduledTime())
                                .assignedToName(t.getAssignedTo() != null ? t.getAssignedTo().getName() : null)
                                .build())
                        .collect(Collectors.toList());
            }

            planResponse = DiagnosisResponse.TreatmentPlanResponse.builder()
                    .planId(plan.getPlanId())
                    .remedyText(plan.getRemedyText())
                    .adminNotes(plan.getAdminNotes())
                    .status(plan.getStatus())
                    .createdAt(plan.getCreatedAt())
                    .approvedAt(plan.getApprovedAt())
                    .approvedByName(plan.getApprovedBy() != null ? plan.getApprovedBy().getName() : null)
                    .tasks(taskResponses)
                    .build();
        }

        return DiagnosisResponse.builder()
                .diagnosisId(d.getDiagnosisId())
                .diseaseName(d.getDiseaseName())
                .confidenceScore(d.getConfidenceScore())
                .top3Predictions(d.getTop3Predictions())
                .status(d.getStatus())
                .createdAt(d.getCreatedAt())
                .detectedByUserId(d.getDetectedBy().getUserId())
                .detectedByName(d.getDetectedBy().getName())
                .plantId(d.getPlantInventory() != null ? d.getPlantInventory().getPlantId() : null)
                .sectionId(d.getSections() != null ? d.getSections().getSectionId() : null)
                .sectionName(d.getSections() != null ? d.getSections().getName() : null)
                .imageUrls(imageUrls)
                .treatmentPlan(planResponse)
                .build();
    }
}
