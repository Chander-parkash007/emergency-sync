package com.emergencysync.ambulance.dto;

import com.emergencysync.ambulance.domain.AmbulanceStatus;
import com.emergencysync.user.domain.User;
import com.fasterxml.jackson.annotation.JsonProperty;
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
public class AmbulanceResponse {
    private UUID id;
    private String vehicleNo;
    private String registrationNo;
    private AmbulanceStatus status;
    private Double longitude;
    private Double latitude;
    private Instant locationUpdatedAt;
    private UUID assignedUserId;
    @JsonProperty("isActive")
    private boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}
