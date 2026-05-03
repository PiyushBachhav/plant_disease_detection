package com.plantcare.nursery_expert.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Represents a plant disease known to the system.
 *
 * Design decisions:
 * - remedy is the auto-generated treatment text (from RemedyMappingService)
 *   so admins have a starting point when approving TreatmentPlans
 * - description provides human-readable detail shown in the UI
 */
@Entity
@Table(name = "disease")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Disease {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "disease_id")
    private Long diseaseId;

    /**
     * Must match the ML model's class_name exactly
     * e.g. "Tomato___Early_blight", "Apple___Apple_scab"
     */
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Pre-mapped remedy text — populated at startup by DataInitializer
     * and sourced from RemedyMappingService
     */
    @Column(name = "remedy", columnDefinition = "TEXT")
    private String remedy;

    @OneToMany(mappedBy = "disease", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Diagnosis> diagnoses;
}
