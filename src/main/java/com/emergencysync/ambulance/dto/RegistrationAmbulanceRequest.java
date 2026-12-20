package com.emergencysync.ambulance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegistrationAmbulanceRequest {
    @NotBlank(message = "Vehicle number is required")
    private String vehicleNo;
    @NotBlank(message = "Registration number is required")
    private String registrationNo;
    private UUID assignedUserId;
}
