package com.emergencysync.ambulance.dto;

import com.emergencysync.ambulance.domain.AmbulanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateAmbulanceStatusRequest {

    @NotNull(message = "Status is required")
    private AmbulanceStatus status;
}
