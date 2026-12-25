package com.emergencysync.emergency.domain;

import com.emergencysync.ambulance.domain.Ambulance;
import com.emergencysync.hospital.domain.Hospital;
import com.emergencysync.user.domain.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.geolatte.geom.G2D;
import org.geolatte.geom.Geometries;
import org.geolatte.geom.Point;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "emergency_cases")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyCases {
    @Id
    @UuidGenerator
    private UUID id;

    @Column(name = "case_number", nullable = false,unique = true)
    private String CaseNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ambulance_id", nullable = false)
    private Ambulance ambulance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User user;

@Column(nullable = false, name = "patient_name")
    private String patientName;
@Column(name = "patient_age", nullable = false)
    private String patientAge;
@Column(name = "patient_gender", nullable = false)
    private String patientGender;
@Column(name = "reported_injuries", columnDefinition = "TEXT")
private String reportedInjuries;
@Column(name = "reported_symptoms", columnDefinition = "TEXT")
private String reportedSymptoms;
@Column(name = "vital_signs", columnDefinition = "jsonb")
private String vitalSigns;
@Column(name = "additional_notes", columnDefinition = "TEXT")
private String additionalNotes;

@Column(name = "ai_summary", columnDefinition = "TEXT")
private String aiSummary;
@Column(name = "ai_structured_data", columnDefinition = "jsonb")
    private String aiStructuredData;
@Column(name = "ai_processed_at")
    private Instant aiProcessedAt;

@Column(name = "incident_location", nullable = false, columnDefinition = "geometry(Point,4326)")
    private Point<G2D> incidentLocation;
@Column(name = "incident_address")
    private String incidentAddress;
@Column(nullable = false)
private CaseStatus status = CaseStatus.CREATED;

@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_hospital_id")
    private Hospital confirmedHospital;
@Column(name = "confirmed_at")
    private Instant confirmedAt;


@Column(name = "arrived_at")
    private Instant arrivedAt;
@Column(name = "handover_completed_at")
    private Instant handoverCompletedAt;

@Column(name = "created_at")
    private Instant createdAt;
@Column(name = "updated_at")
    private Instant updatedAt;

@PrePersist
    protected void atCreated(){
    createdAt = Instant.now();
    updatedAt = Instant.now();
}
@PreUpdate
    protected void  atUpdated(){
    updatedAt = Instant.now();
}






}
