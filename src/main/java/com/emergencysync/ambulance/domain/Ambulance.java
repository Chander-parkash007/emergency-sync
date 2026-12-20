package com.emergencysync.ambulance.domain;

import com.emergencysync.user.domain.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ambulances")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ambulance {

    @Id
    @UuidGenerator
    private UUID id;
    @Column(name = "vehicle_no", unique = true,nullable = false)
     private String vehicleNo;
    @Column(name = "registration_no", unique = true,nullable = false)
    private String registrationNo;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AmbulanceStatus status;
    @Column(columnDefinition = "geometry(Point, 4326)", name = "current_location")
    private Point<G2D> location;
    @Column(name = "location_updated_at")
    private Instant locationUpdatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;

@Column(name = "is_active")
    private boolean isActive = true;


@Column(name = "created_at", nullable = false, updatable = false)
private Instant createdAt;
@Column(nullable = false, name = "updated_at")
private Instant updatedAt;
@PrePersist
    protected void onCreate(){
    createdAt = Instant.now();
    updatedAt = Instant.now();
}
@PreUpdate
    protected void onUpdate(){
    updatedAt = Instant.now();
    }


}
