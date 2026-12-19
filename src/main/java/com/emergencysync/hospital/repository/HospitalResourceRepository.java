package com.emergencysync.hospital.repository;

import com.emergencysync.hospital.domain.Hospital;
import com.emergencysync.hospital.domain.HospitalResource;
import com.emergencysync.hospital.domain.ResourceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HospitalResourceRepository extends JpaRepository<HospitalResource, UUID> {


    List<HospitalResource> findAllByHospital(Hospital hospital);

    Optional<HospitalResource> findByHospitalAndResourceType(Hospital hospital, ResourceType resourceType);

    boolean existsByHospitalAndResourceType(Hospital hospital, ResourceType resourceType);
    List<HospitalResource> findAllByHospitalAndAvailableCountGreaterThan(Hospital hospital, int count);
}
