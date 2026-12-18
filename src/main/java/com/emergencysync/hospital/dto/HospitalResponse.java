package com.emergencysync.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HospitalResponse {
    private UUID id;
    private String name;
    private String registrationNo;
    private String address;
    private String city;
    private String phone;
    private String email;
    private double latitude;
    private double longitude;
    private Boolean isActive;
    private Boolean isAcceptingEmergencies;
    private UUID createdBy;
    private Instant createdAt;
    private Instant updatedAt;



}
