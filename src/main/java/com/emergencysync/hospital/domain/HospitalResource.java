package com.emergencysync.hospital.domain;

import com.emergencysync.user.domain.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "hospital_resources")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HospitalResource {

    @Id
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;
    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", nullable = false)
    private ResourceType resourceType;
    @Column(name = "total_count",nullable = false)
    private int totalCount;
    @Column(name = "available_count", nullable = false)
    private int availableCount;
    @Column(nullable = false, name = "last_updated_at")
    private Instant lastUpdatedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;
@Version
    private int version;
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    private void onCreate(){
        createdAt = Instant.now();
        updatedAt = Instant.now();
        lastUpdatedAt = Instant.now();
    }

    @PreUpdate
    private void onUpdate(){
        updatedAt = Instant.now();
        lastUpdatedAt = Instant.now();
    }
}
