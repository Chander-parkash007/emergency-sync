package com.emergencysync.ambulance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationUpdateResponse {
    private UUID id;
    private String vehicleNo;
    private Double longitude;
    private Double latitude;
    private Instant locationUpdatedAt;
}
