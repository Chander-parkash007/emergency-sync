package com.emergencysync.hospital.controller;

import com.emergencysync.hospital.dto.CreateHospitalRequest;
import com.emergencysync.hospital.dto.HospitalResponse;
import com.emergencysync.hospital.dto.UpdateHospitalRequest;
import com.emergencysync.hospital.service.HospitalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/hospitals")
public class HospitalController {
private final HospitalService service;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<HospitalResponse>
    createHospital(@Valid @RequestBody CreateHospitalRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createHospital(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospitalResponse> getById(@PathVariable UUID id){
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<HospitalResponse>
    updateHospital(@PathVariable UUID id, @RequestBody UpdateHospitalRequest request){
        return ResponseEntity.status(HttpStatus.OK).body(service.updateHospital(id,request));
    }

    @PatchMapping("/{id}/toggle-accepting")
    @PreAuthorize("hasRole('HOSPITAL_ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> toggleAccepting(@PathVariable UUID id){
        service.toggleAcceptingEmergencies(id);
        return ResponseEntity.ok().build();
    }
}
