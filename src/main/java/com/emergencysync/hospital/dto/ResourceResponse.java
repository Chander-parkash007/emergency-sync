package com.emergencysync.hospital.dto;

import com.emergencysync.hospital.domain.ResourceType;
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
public class ResourceResponse {

    private UUID id;
    private UUID hospitalId;
    private ResourceType resourceType;
    private int totalCount;
    private int availableCount;
    private Instant lastUpdatedAt;
    private int version;

}
