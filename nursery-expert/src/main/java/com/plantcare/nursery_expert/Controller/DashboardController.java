package com.plantcare.nursery_expert.Controller;

import com.plantcare.nursery_expert.DTO.response.DashboardSummary;
import com.plantcare.nursery_expert.DTO.response.DiseaseTrend;
import com.plantcare.nursery_expert.DTO.response.ApiResponse;
import com.plantcare.nursery_expert.Service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET /api/dashboard/summary        — aggregate stats (ADMIN only)
 * GET /api/dashboard/disease-trends — disease occurrence trends (ADMIN only)
 */
@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummary>> getSummary() {
        DashboardSummary summary = dashboardService.getSummary();
        return ResponseEntity.ok(ApiResponse.success("Dashboard summary", summary));
    }

    @GetMapping("/disease-trends")
    public ResponseEntity<ApiResponse<List<DiseaseTrend>>> getDiseaseTrends() {
        List<DiseaseTrend> trends = dashboardService.getDiseaseTrends();
        return ResponseEntity.ok(ApiResponse.success("Disease trends", trends));
    }

    @GetMapping("/disease-trends/monthly")
    public ResponseEntity<ApiResponse<List<DiseaseTrend>>> getMonthlyTrends() {
        List<DiseaseTrend> trends = dashboardService.getMonthlyDiseaseTrends();
        return ResponseEntity.ok(ApiResponse.success("Monthly disease trends", trends));
    }
}
