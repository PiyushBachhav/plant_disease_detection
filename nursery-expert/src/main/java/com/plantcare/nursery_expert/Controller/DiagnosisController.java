package com.plantcare.nursery_expert.Controller;

import com.plantcare.nursery_expert.DTO.request.ApproveRequest;
import com.plantcare.nursery_expert.DTO.request.AssignTaskRequest;
import com.plantcare.nursery_expert.DTO.response.ApiResponse;
import com.plantcare.nursery_expert.DTO.response.DiagnosisResponse;
import com.plantcare.nursery_expert.Entity.User;
import com.plantcare.nursery_expert.Service.DiagnosisService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * POST /api/diagnoses               — create diagnosis (upload image)
 * GET  /api/diagnoses               — list diagnoses (admin=all, worker=own)
 * GET  /api/diagnoses/{id}          — get single diagnosis
 * POST /api/diagnoses/{id}/approve  — admin approve/reject
 * POST /api/diagnoses/{id}/assign   — admin assign task to worker
 */
@RestController
@RequestMapping("/api/diagnoses")
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    public DiagnosisController(DiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    /**
     * Multipart endpoint: image file + plant/section IDs.
     * Content-Type: multipart/form-data
     *
     * Example with curl:
     *   curl -X POST http://localhost:8080/api/diagnoses \
     *     -H "Authorization: Bearer <jwt>" \
     *     -F "file=@/path/to/image.jpg" \
     *     -F "plantId=1" \
     *     -F "sectionId=1"
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DiagnosisResponse>> createDiagnosis(
            @RequestPart("file")    MultipartFile file,
            @RequestParam("plantId")   Long plantId,
            @RequestParam("sectionId") Long sectionId,
            @AuthenticationPrincipal User currentUser) {

        DiagnosisResponse response = diagnosisService.createDiagnosis(file, plantId, sectionId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Diagnosis created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DiagnosisResponse>>> getAllDiagnoses(
            @AuthenticationPrincipal User currentUser) {

        List<DiagnosisResponse> list = diagnosisService.getAllDiagnoses(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Diagnoses retrieved", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DiagnosisResponse>> getDiagnosisById(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {

        DiagnosisResponse response = diagnosisService.getDiagnosisById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Diagnosis retrieved", response));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DiagnosisResponse>> approveDiagnosis(
            @PathVariable Long id,
            @RequestBody ApproveRequest request,
            @AuthenticationPrincipal User admin) {

        DiagnosisResponse response = diagnosisService.approveDiagnosis(id, request, admin);
        String msg = request.isReject() ? "Diagnosis rejected" : "Diagnosis approved";
        return ResponseEntity.ok(ApiResponse.success(msg, response));
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DiagnosisResponse>> assignTask(
            @PathVariable Long id,
            @Valid @RequestBody AssignTaskRequest request,
            @AuthenticationPrincipal User admin) {

        DiagnosisResponse response = diagnosisService.assignTask(id, request, admin);
        return ResponseEntity.ok(ApiResponse.success("Task assigned successfully", response));
    }
}
