package com.emergencysync.hospital.repository;

import com.emergencysync.hospital.domain.Hospital;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HospitalRepository extends JpaRepository<Hospital, UUID> {
    Optional<Hospital> findByRegistrationNo(String registrationNo);

    Optional<Hospital> findById(UUID id);
    boolean existsByRegistrationNo(String registrationNo);
    List<Hospital> findAllByCity(String city);

    List<Hospital> findAllByCityAndIsAcceptingEmergencies
            (String city, Boolean isAcceptingEmergencies);
    List<Hospital> findAllByIsActiveAndIsAcceptingEmergencies(
            boolean isActive, boolean isAcceptingEmergencies);

}

