package com.emergencysync.hospital.service;

import com.emergencysync.hospital.domain.Hospital;
import com.emergencysync.hospital.dto.CreateHospitalRequest;
import com.emergencysync.hospital.dto.HospitalResponse;
import com.emergencysync.hospital.dto.UpdateHospitalRequest;
import com.emergencysync.hospital.repository.HospitalRepository;
import lombok.RequiredArgsConstructor;
import org.geolatte.geom.G2D;
import org.geolatte.geom.Geometries;
import org.geolatte.geom.Point;
import org.geolatte.geom.crs.CoordinateReferenceSystem;
import org.geolatte.geom.crs.CoordinateReferenceSystems;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HospitalService {
    private final HospitalRepository hospitalRepository;

    @Transactional
    public HospitalResponse createHospital(CreateHospitalRequest request){
         if (hospitalRepository.existsByRegistrationNo(request.getRegistrationNo())){
             throw new IllegalArgumentException
                     ("Hospital already exists with this registration number : "+ request.getRegistrationNo());
         }
        Point<G2D> location = Geometries.mkPoint(
                new G2D(request.getLongitude(), request.getLatitude()),
                CoordinateReferenceSystems.WGS84
        );
         Hospital hospital = Hospital.builder()
                 .name(request.getName())
                 .address(request.getAddress())
                 .city(request.getCity())
                 .email(request.getEmail())
                 .phone(request.getPhone())
                 .registrationNo(request.getRegistrationNo())
                 .location(location)
                 .isAcceptingEmergencies(true)
                 .isActive(true)
                 .build();

         Hospital saved = hospitalRepository.save(hospital);
         return toResponse(saved);

    }

    public HospitalResponse getById(UUID id){
Hospital hospital = hospitalRepository.findById(id)
        .orElseThrow(()-> new IllegalArgumentException("Hospital not found with id : "+id));
return toResponse(hospital);
    }


@Transactional
    public HospitalResponse updateHospital(UUID id,UpdateHospitalRequest request){
 Hospital hospital = hospitalRepository.findById(id).
         orElseThrow(()-> new IllegalArgumentException("Hospital not found with id : "+id));

    if (request.getName() != null) hospital.setName(request.getName());
    if (request.getAddress() != null) hospital.setAddress(request.getAddress());
    if (request.getCity() != null) hospital.setCity(request.getCity());
    if (request.getPhone() != null) hospital.setPhone(request.getPhone());
    if (request.getEmail() != null) hospital.setEmail(request.getEmail());
    if (request.getIsActive() != null) hospital.setIsActive(request.getIsActive());
    if (request.getIsAcceptingEmergencies() != null)
        hospital.setIsAcceptingEmergencies(request.getIsAcceptingEmergencies());

    Hospital saved = hospitalRepository.save(hospital);
    return toResponse(saved);
    }

    public void toggleAcceptingEmergencies(UUID id){
        Hospital hospital = hospitalRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Hospital not found with id : "+id));
        hospital.setIsAcceptingEmergencies(!hospital.getIsAcceptingEmergencies());
        hospitalRepository.save(hospital);

    }


    private HospitalResponse toResponse(Hospital hospital){
        return HospitalResponse.builder()
                .id(hospital.getId())
                .registrationNo(hospital.getRegistrationNo())
                .name(hospital.getName())
                .address(hospital.getAddress())
                .city(hospital.getCity())
                .email(hospital.getEmail())
                .phone(hospital.getPhone())
                .latitude(hospital.getLocation().getPosition().getLat())
                .longitude(hospital.getLocation().getPosition().getLon())
                .isActive(hospital.getIsActive())
                .isAcceptingEmergencies(hospital.getIsAcceptingEmergencies())
                .createdBy(hospital.getCreatedBy() != null ? hospital.getCreatedBy().getId() : null)
                .createdAt(hospital.getCreatedAt())
                .updatedAt(hospital.getUpdatedAt())
                .build();
    }

}
