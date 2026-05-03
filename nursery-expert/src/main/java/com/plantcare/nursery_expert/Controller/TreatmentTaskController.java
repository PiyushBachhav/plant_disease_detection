package com.plantcare.nursery_expert.Controller;

import com.plantcare.nursery_expert.DTO.TreatmentTaskDTO;
import com.plantcare.nursery_expert.DTO.response.ApiResponse;
import com.plantcare.nursery_expert.Entity.User;
import com.plantcare.nursery_expert.Enum.Status;
import com.plantcare.nursery_expert.Service.TreatmentTaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TreatmentTaskController {

    private final TreatmentTaskService taskService;

    public TreatmentTaskController(TreatmentTaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TreatmentTaskDTO>>> getMyTasks(
            @AuthenticationPrincipal User currentUser) {
        List<TreatmentTaskDTO> tasks = taskService.getTasks(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Tasks retrieved", tasks));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TreatmentTaskDTO>> updateStatus(
            @PathVariable Long id,
            @RequestParam Status status) {
        TreatmentTaskDTO updated = taskService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Task status updated", updated));
    }
}
