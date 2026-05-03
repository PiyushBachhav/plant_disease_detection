package com.plantcare.nursery_expert.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * A row in the plant inventory — represents physical plants in a nursery section.
 *
 * Design fix: plantType is @ManyToOne (many inventory rows can share the same
 * PlantType). The previous @OneToOne was incorrect — e.g., "Rose" type can
 * appear in 100 inventory rows.
 */
@Entity
@Table(name = "plant_inventory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlantInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plant_id")
    private Long plantId;

    @Column(name = "age_in_days")
    private Integer ageInDays;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "arrival_date")
    private LocalDateTime arrivalDate;

    // ── Relationships ──────────────────────────────────────────

    /** Fixed: was @OneToOne — a plant type can exist in many inventory rows */
    @ManyToOne(fetch = FetchType.LAZY,
               cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "plant_type_id")
    private PlantTypes plantType;

    @ManyToOne(fetch = FetchType.LAZY,
               cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "batch_id")
    private Batches batches;

    @ManyToOne(fetch = FetchType.LAZY,
               cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "section_id")
    private Sections sections;

    @OneToMany(mappedBy = "plantInventory", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Diagnosis> diagnosis;
}
