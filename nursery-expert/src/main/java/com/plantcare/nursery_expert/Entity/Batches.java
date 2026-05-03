package com.plantcare.nursery_expert.Entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "batches")
public class Batches {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "batch_id")
    private Long batchId;

    @Column(name = "supplier_name")
    private String supplierName;

    @Column(name = "purchase_date")
    private LocalDateTime purchaseDate;

    //if a batch is deleted we don't want an associated batch item to be deleted.
    @OneToMany(mappedBy = "batch" , cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    private List<BatchItems> batchItems;

    @OneToMany(mappedBy = "batches", cascade = {CascadeType.DETACH,CascadeType.MERGE,CascadeType.PERSIST,CascadeType.REFRESH})
    private List<PlantInventory> plantInventories;


}
