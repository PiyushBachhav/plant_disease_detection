package com.plantcare.nursery_expert.Entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Represents one line item in a supplier batch: a specific plant type
 * and how many were purchased in that batch.
 *
 * Bug fix: removed the erroneous import of org.hibernate.engine.jdbc.batch.spi.Batch
 */
@Entity
@Table(name = "batch_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchItems {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "batch_item_id")
    private Long batchItemId;

    @Column(name = "quantity")
    private Integer quantity;

    @ManyToOne(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "batch_id")
    private Batches batch;

    @ManyToOne(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "plant_type_id")
    private PlantTypes plantTypes;
}
