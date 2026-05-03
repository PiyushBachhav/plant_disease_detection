package com.plantcare.nursery_expert.Entity;

import com.plantcare.nursery_expert.Enum.DiagnosisStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Core entity that records one plant disease detection event.
 *
 * Design decisions:
 * - top3Predictions stored as a JSON string (avoids an extra table for 3 values)
 * - status drives the admin approval workflow (PENDING_REVIEW → APPROVED/REJECTED)
 * - One diagnosis can have many images (multiple angles of the same plant)
 * - One diagnosis can produce one TreatmentPlan (admin approves/edits it)
 */
@Entity
@Table(name = "diagnosis")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Diagnosis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "diagnosis_id")
    private Long diagnosisId;

    /** Raw prediction label returned by the ML model */
    @Column(name = "disease_name", nullable = false)
    private String diseaseName;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    /**
     * JSON string containing the top-3 predictions from the ML model.
     * e.g. [{"disease":"Tomato__Early_blight","confidence":92.3}, ...]
     * Using @Lob / columnDefinition TEXT to store arbitrarily long JSON.
     */
    @Column(name = "top3_predictions", columnDefinition = "TEXT")
    private String top3Predictions;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private DiagnosisStatus status = DiagnosisStatus.PENDING_REVIEW;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ── Relationships ──────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plant_id")
    private PlantInventory plantInventory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id")
    private Sections sections;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "detected_by", nullable = false)
    private User detectedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_id")
    private Disease disease;

    /** A Diagnosis produces at most one TreatmentPlan (admin may create it later) */
    @OneToOne(mappedBy = "diagnosis", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private TreatmentPlans treatmentPlan;

    /** Multiple images can be attached to a single diagnosis */
    @OneToMany(mappedBy = "diagnosis", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DiagnosisImage> images = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
