package com.emergencysync.auth.dto;

import com.emergencysync.user.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDto {
    private String token;
    private UUID userId;
    private String email;
    private String fullName;
    private Role role;

}
