package com.plantcare.nursery_expert.DTO.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveRequest {

    /** Optional: admin can edit the auto-generated remedy before approving */
    private String editedRemedy;

    /** Admin notes to attach to the treatment plan */
    private String adminNotes;

    /** If true, admin is rejecting this diagnosis (false = approve) */
    private boolean reject = false;
}
