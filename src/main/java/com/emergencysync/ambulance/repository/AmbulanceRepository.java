package com.emergencysync.ambulance.repository;

import com.emergencysync.ambulance.domain.Ambulance;
import com.emergencysync.ambulance.domain.AmbulanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AmbulanceRepository extends JpaRepository<Ambulance, UUID> {
    Optional<Ambulance> findByVehicleNo(String vehicleNo);

    Optional<Ambulance> findByRegistrationNo(String registrationNo);

    boolean existsByVehicleNo(String vehicleNo);

    boolean existsByRegistrationNo(String registrationNo);

    List<Ambulance> findAllByStatus(AmbulanceStatus status);

    List<Ambulance> findAllByIsActiveTrue();





}
