package com.emergencysync.ambulance.service;

import com.emergencysync.ambulance.domain.Ambulance;
import com.emergencysync.ambulance.domain.AmbulanceStatus;
import com.emergencysync.ambulance.dto.*;
import com.emergencysync.ambulance.repository.AmbulanceRepository;
import com.emergencysync.user.domain.User;
import com.emergencysync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.geolatte.geom.G2D;
import org.geolatte.geom.Geometries;
import org.geolatte.geom.Point;
import org.geolatte.geom.crs.CoordinateReferenceSystems;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AmbulanceService {
    private final AmbulanceRepository ambulanceRepository;
    private final UserRepository userRepository;
@Transactional
    public AmbulanceResponse registerAmbulance(RegistrationAmbulanceRequest request){
 if (ambulanceRepository.existsByRegistrationNo(request.getRegistrationNo())) {
     throw new IllegalStateException("Ambulance already exists with registration number : " + request.getRegistrationNo());
 }
     if (ambulanceRepository.existsByVehicleNo(request.getVehicleNo())){
         throw new IllegalStateException("Ambulance already exists with vehicle number : "+request.getVehicleNo());
     }

    User assignedUser = null;
    if (request.getAssignedUserId() != null) {
        assignedUser = userRepository.findById(request.getAssignedUserId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found with id: " + request.getAssignedUserId()
                ));
    }

        Ambulance ambulance = Ambulance.builder()
                .vehicleNo(request.getVehicleNo())
                .registrationNo(request.getRegistrationNo())
                .assignedUser(assignedUser)
                .status(AmbulanceStatus.AVAILABLE)
                .isActive(true)
                .build();
         Ambulance saved = ambulanceRepository.save(ambulance);
         return toResponse(saved);
    }
@Transactional
    public AmbulanceStatusResponse updateStatus(UUID id, UpdateAmbulanceStatusRequest request){
    Ambulance ambulance = ambulanceRepository.findById(id).orElseThrow(()->
            new IllegalArgumentException("Ambulance not found with id : "+id));

    AmbulanceStatus previousStatus = ambulance.getStatus();

    if (!ambulance.getStatus().isValidTransition(request.getStatus())){
        throw new IllegalStateException("Invalid status transition from : "+previousStatus +" to : "+request.getStatus());
    }
    ambulance.setStatus(request.getStatus());
    Ambulance saved = ambulanceRepository.save(ambulance);
    return AmbulanceStatusResponse.builder()
            .id(ambulance.getId())
            .vehicleNo(ambulance.getVehicleNo())
            .previousStatus(previousStatus)
            .currentStatus(request.getStatus())
            .build();




    }
@Transactional
    public LocationUpdateResponse locationUpdate(UUID id, Double longitude, Double latitude){
    Ambulance ambulance = ambulanceRepository.findById(id).orElseThrow(()->
            new IllegalArgumentException("Ambulance not found with id : "+id));

        Point<G2D> location = Geometries.mkPoint(new G2D(longitude,latitude), CoordinateReferenceSystems.WGS84);

        ambulance.setLocation(location);
        ambulance.setLocationUpdatedAt(Instant.now());
        ambulanceRepository.save(ambulance);
        return LocationUpdateResponse.builder()
                .id(ambulance.getId())
                .vehicleNo(ambulance.getVehicleNo())
                .latitude(latitude)
                .longitude(longitude)
                .locationUpdatedAt(ambulance.getLocationUpdatedAt())
                .build();

    }
    public AmbulanceResponse getById(UUID id){
    Ambulance ambulance = ambulanceRepository.findById(id).orElseThrow(()->
            new IllegalArgumentException("Ambulance not found with id : "+id));

    return toResponse(ambulance);
    }

    public List<AmbulanceResponse> getAllAvailable(){
    List<Ambulance> ambulanceList = ambulanceRepository.findAllByStatus(AmbulanceStatus.AVAILABLE);
    return ambulanceList.stream()
            .map(this::toResponse).collect(Collectors.toList());
    }

    private AmbulanceResponse toResponse(Ambulance ambulance){
        return AmbulanceResponse.builder()
                .id(ambulance.getId())
                .vehicleNo(ambulance.getVehicleNo())
                .registrationNo(ambulance.getRegistrationNo())
                .status(ambulance.getStatus())
                .latitude(ambulance.getLocation() != null ?
                        ambulance.getLocation().getPosition().getLat() : null)
                .longitude(ambulance.getLocation() != null ?
                        ambulance.getLocation().getPosition().getLon() : null)
                .locationUpdatedAt(ambulance.getLocationUpdatedAt())
                .assignedUserId(ambulance.getAssignedUser() != null ?
                        ambulance.getAssignedUser().getId() : null)
                .isActive(ambulance.isActive())
                .createdAt(ambulance.getCreatedAt())
                .updatedAt(ambulance.getUpdatedAt())
                .build();
    }
}
