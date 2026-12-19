package com.emergencysync.hospital.dto;

import com.emergencysync.hospital.domain.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddResourceRequest {
    private UUID hospitalId;
    private ResourceType resourceType;
    private int totalCount;
    private int availableCount;
}
