package com.plantcare.nursery_expert.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an image attached to a diagnosis.
 * Multiple images can be taken from different angles of the same plant.
 * Only the URL/path is stored — never binary data in the database.
 */
@Entity
@Table(name = "diagnosis_image")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "image_id")
    private Long imageId;

    /** Relative path or full URL to the stored image */
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    /** Original filename for display purposes */
    @Column(name = "original_filename")
    private String originalFilename;

    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diagnosis_id", nullable = false)
    private Diagnosis diagnosis;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}
