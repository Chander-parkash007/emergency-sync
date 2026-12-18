package com.emergencysync.hospital.domain;

import com.emergencysync.user.domain.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;
import org.hibernate.annotations.UuidGenerator;
import org.w3c.dom.Text;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "hospitals")
@Builder
public class Hospital {

    @Id
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true, name = "registration_no")
    private String registrationNo;
    @Column(nullable = false,columnDefinition = "TEXT" )
    private String address;
    @Column(nullable = false)
    private String city;
    @Column(nullable = false)
    private String phone;
    @Column
    private String email;
    @Column(columnDefinition = "geometry(Point, 4326)")
    private Point<G2D> location;
    @Column(nullable = false)
    private Boolean isActive = true;
    @Column(name = "is_accepting_emergencies",nullable = false)
    private Boolean isAcceptingEmergencies = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @PrePersist
    protected void onCreate(){
        createdAt = Instant.now();
        updatedAt = Instant.now();

    }
    @Column(name = "updated_at")
    private Instant updatedAt;
    @PreUpdate
    protected void onUpdate(){
        updatedAt = Instant.now();
    }


}
