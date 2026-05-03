package com.plantcare.nursery_expert.Entity;

import com.plantcare.nursery_expert.Enum.DiagnosisStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the treatment plan created after a diagnosis.
 *
 * Workflow:
 * 1. System auto-creates a plan with remedy from RemedyMappingService (status = PENDING_REVIEW)
 * 2. Admin reviews, optionally edits remedyText, then approves (status = APPROVED)
 * 3. Admin assigns tasks to workers
 *
 * Design decisions:
 * - OneToOne with Diagnosis (each diagnosis gets exactly one plan)
 * - createdByAdmin references the User who approved (null until approved)
 * - remedyText is the final approved remedy (may differ from auto-generated one)
 */
@Entity
@Table(name = "treatment_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TreatmentPlans {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    private Long planId;

    /** Auto-generated remedy text (from RemedyMappingService at diagnosis time) */
    @Column(name = "remedy_text", columnDefinition = "TEXT")
    private String remedyText;

    /** Admin's notes when approving / editing */
    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private DiagnosisStatus status = DiagnosisStatus.PENDING_REVIEW;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    // ── Relationships ──────────────────────────────────────────

    /** Admin who approved this plan — null until the plan is approved */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diagnosis_id", nullable = false)
    private Diagnosis diagnosis;

    @OneToMany(mappedBy = "treatmentPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TreatmentTask> tasks = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
