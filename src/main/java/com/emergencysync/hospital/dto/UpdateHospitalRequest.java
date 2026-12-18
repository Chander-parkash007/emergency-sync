package com.emergencysync.hospital.dto;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateHospitalRequest {

    private String name;
    private String address;
    @Email
    private String email;
    private String city;
    private String phone;
    private Boolean isActive;
    private Boolean isAcceptingEmergencies;
}
