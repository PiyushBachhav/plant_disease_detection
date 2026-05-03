package com.plantcare.nursery_expert.DTO.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DashboardSummary {
    private long totalDiagnoses;
    private long pendingApprovals;
    private long approvedDiagnoses;
    private long totalActiveTasks;
    private long completedTasks;
    private long totalPlants;
    private long totalSections;
    private long totalUsers;
}
