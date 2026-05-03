package com.plantcare.nursery_expert.DTO.response;

import com.plantcare.nursery_expert.Enum.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {
    private String token;
    private String tokenType;
    private Long   userId;
    private String name;
    private String email;
    private Role   role;
}
