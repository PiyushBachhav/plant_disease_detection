package com.plantcare.nursery_expert.Controller;

import com.plantcare.nursery_expert.DTO.response.ApiResponse;
import com.plantcare.nursery_expert.Entity.Sections;
import com.plantcare.nursery_expert.Service.SectionService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD REST API for nursery sections.
 *
 * GET    /api/sections
 * GET    /api/sections/{id}
 * POST   /api/sections
 * PUT    /api/sections/{id}
 * DELETE /api/sections/{id}
 */
@RestController
@RequestMapping("/api/sections")
public class SectionController {

    private final SectionService sectionService;

    public SectionController(SectionService sectionService) {
        this.sectionService = sectionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Sections>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Sections retrieved", sectionService.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Sections>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Section retrieved", sectionService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Sections>> create(
            @RequestParam @NotBlank String name,
            @RequestParam(required = false) String description) {

        Sections section = sectionService.create(name, description);
        return ResponseEntity.ok(ApiResponse.success("Section created", section));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Sections>> update(
            @PathVariable Long id,
            @RequestParam @NotBlank String name,
            @RequestParam(required = false) String description) {

        Sections section = sectionService.update(id, name, description);
        return ResponseEntity.ok(ApiResponse.success("Section updated", section));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        sectionService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Section deleted"));
    }
}
