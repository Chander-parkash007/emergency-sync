package com.emergencysync.ambulance.dto;

import com.emergencysync.ambulance.domain.AmbulanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceStatusResponse {
    private UUID id;
    private String vehicleNo;
    private AmbulanceStatus previousStatus;
    private AmbulanceStatus currentStatus;
}
