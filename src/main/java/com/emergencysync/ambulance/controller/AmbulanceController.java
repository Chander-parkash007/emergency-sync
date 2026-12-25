package com.emergencysync.ambulance.controller;

import com.emergencysync.ambulance.dto.*;
import com.emergencysync.ambulance.service.AmbulanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ambulances")
@RequiredArgsConstructor
public class AmbulanceController {

private final AmbulanceService ambulanceService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<AmbulanceResponse> registerAmbulance(@RequestBody @Valid RegistrationAmbulanceRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(ambulanceService.registerAmbulance(request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('AMBULANCE_ATTENDANT')")
    public ResponseEntity<AmbulanceStatusResponse> updateStatus(@PathVariable UUID id, @Valid @RequestBody UpdateAmbulanceStatusRequest request){
        return ResponseEntity.ok(ambulanceService.updateStatus(id,request));
    }

    @PatchMapping("/{id}/location")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('AMBULANCE_ATTENDANT')")
    public ResponseEntity<LocationUpdateResponse> updateLocation(@PathVariable UUID id, @RequestParam Double longitude, @RequestParam Double latitude){
        return ResponseEntity.ok(ambulanceService.locationUpdate(id, longitude, latitude));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AmbulanceResponse> getById(@PathVariable UUID id){
        return ResponseEntity.ok(ambulanceService.getById(id));
    }

    @GetMapping("/available")
    public ResponseEntity<List<AmbulanceResponse>> getAllAvailable(){
        return ResponseEntity.ok(ambulanceService.getAllAvailable());
    }




}
