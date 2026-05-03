package com.plantcare.nursery_expert.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * A physical section/zone inside the nursery (e.g. "Section-1A", "Greenhouse-B").
 *
 * Design fix: Added @GeneratedValue — the original entity had @Id without
 * auto-generation, requiring callers to set IDs manually (error-prone).
 */
@Entity
@Table(name = "sections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sections {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "section_id")
    private Long sectionId;

    /** e.g. "Sec-1A", "Greenhouse-B" */
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "description")
    private String description;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "sections",
               cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @Builder.Default
    private List<PlantInventory> plantInventories = new ArrayList<>();

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "sections", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Diagnosis> diagnoses = new ArrayList<>();
}
