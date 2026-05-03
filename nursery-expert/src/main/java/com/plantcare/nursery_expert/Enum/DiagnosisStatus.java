package com.plantcare.nursery_expert.Enum;

public enum DiagnosisStatus {
    PENDING_REVIEW,   // newly created, waiting for admin
    APPROVED,         // admin approved the treatment plan
    REJECTED          // admin rejected / false positive
}
