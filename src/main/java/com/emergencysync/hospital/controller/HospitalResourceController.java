package com.emergencysync.hospital.controller;

import com.emergencysync.hospital.dto.AddResourceRequest;
import com.emergencysync.hospital.dto.ResourceResponse;
import com.emergencysync.hospital.service.HospitalResourceService;
import com.emergencysync.hospital.service.HospitalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class HospitalResourceController {
    private final HospitalResourceService service;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('HOSPITAL_ADMIN')")
    public ResponseEntity<ResourceResponse> addResource(@Valid @RequestBody AddResourceRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addResource(request));
    }

@PatchMapping("/{id}/availability")
@PreAuthorize("hasRole('HOSPITAL_STAFF') or hasRole('HOSPITAL_ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ResourceResponse> updateResource(@PathVariable UUID id,@RequestParam int newAvailableCount){
        return ResponseEntity.status(HttpStatus.OK).body(service.updateResource(id,newAvailableCount));

}

@GetMapping("/hospital/{id}")
    public ResponseEntity<List<ResourceResponse>> getAllResource(@PathVariable UUID id){
        return ResponseEntity.ok(service.getAllHospitalResource(id));
}

    @GetMapping("/hospital/{id}/available")
    public ResponseEntity<List<ResourceResponse>> getAllAvailableResource(@PathVariable UUID id){
        return ResponseEntity.ok(service.getAllAvailableResources(id));
    }




}
