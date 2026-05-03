package com.plantcare.nursery_expert.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class PlantTypes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plant_type_id")
    private Long plantTypeId;

    @Column(name = "name")
    private String name;

    @Column(name = "subspecies")
    private String subSpecies;

    @OneToMany(cascade = {CascadeType.DETACH,CascadeType.MERGE,CascadeType.PERSIST,CascadeType.REFRESH}, mappedBy = "plantTypes")
    private List<BatchItems> batchItems;

    @OneToOne(mappedBy = "plantType")
    private PlantInventory plantInventory;
}
