package com.plantcare.nursery_expert.Entity;

import com.plantcare.nursery_expert.Enum.Status;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * A single actionable task assigned to a worker as part of a TreatmentPlan.
 * e.g. "Apply fungicide to section A", "Remove infected leaves"
 */
@Entity
@Table(name = "treatment_task")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TreatmentTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long taskId;

    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "scheduled_time")
    private LocalDateTime scheduledTime;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "worker_notes", columnDefinition = "TEXT")
    private String workerNotes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ── Relationships ──────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private TreatmentPlans treatmentPlan;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
