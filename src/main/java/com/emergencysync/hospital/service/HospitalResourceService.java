package com.emergencysync.hospital.service;

import com.emergencysync.hospital.domain.Hospital;
import com.emergencysync.hospital.domain.HospitalResource;
import com.emergencysync.hospital.dto.AddResourceRequest;
import com.emergencysync.hospital.dto.HospitalResponse;
import com.emergencysync.hospital.dto.ResourceResponse;
import com.emergencysync.hospital.repository.HospitalRepository;
import com.emergencysync.hospital.repository.HospitalResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HospitalResourceService {
private final HospitalResourceRepository repository;
private final HospitalRepository hospitalRepository;

@Transactional
    public ResourceResponse addResource(AddResourceRequest request){
        Hospital hospital = hospitalRepository.findById(request.getHospitalId())
                .orElseThrow(()-> new IllegalArgumentException("Hospital not found with id : "+request.getHospitalId()));

        if (repository.existsByHospitalAndResourceType(hospital,request.getResourceType())){
            throw new IllegalArgumentException
                    ("Resource : "+request.getResourceType()+" already exists for hospital : "+hospital.getName());
        }
        HospitalResource resource = HospitalResource.builder()
                .hospital(hospital)
                .resourceType(request.getResourceType())
                .totalCount(request.getTotalCount())
                .availableCount(request.getAvailableCount())
                .build();
        HospitalResource savedResource = repository.save(resource);
        return toResponse(savedResource);


    }
@Transactional
    public ResourceResponse updateResource (UUID id, int newAvailableCount){
        HospitalResource hospitalResource = repository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Resource not found with id : "+id));
if (newAvailableCount < 0){
    throw new IllegalArgumentException("Available count can not be negative");
}
if (newAvailableCount > hospitalResource.getTotalCount()){
    throw new IllegalArgumentException
            ("Available count can not be greater than total count : "+hospitalResource.getTotalCount());
}
hospitalResource.setAvailableCount(newAvailableCount);
try {
    HospitalResource resource = repository.save(hospitalResource);
    return toResponse(resource);
}catch (ObjectOptimisticLockingFailureException e){
    throw new IllegalStateException(
            "Resource was updated by someone else. Please refresh and try again.");
}
    }


    public List<ResourceResponse> getAllHospitalResource(UUID hospitalId){
        Hospital hospital = hospitalRepository.findById(hospitalId).orElseThrow(()-> new IllegalArgumentException("" +
                "Hospital not found with id : "+hospitalId));
        List<HospitalResource> resources = repository.findAllByHospital(hospital);
        return resources.stream()
                .map(this::toResponse)
                .collect(Collectors.toList() );
    }


    public List<ResourceResponse> getAllAvailableResources(UUID hospitalId){
        Hospital hospital = hospitalRepository.findById(hospitalId).orElseThrow(()->
                new IllegalArgumentException("Hospital not found with id : "+hospitalId));

        List<HospitalResource> resources = repository.findAllByHospitalAndAvailableCountGreaterThan(hospital,0);
        return resources.stream()
                .map(this::toResponse).collect(Collectors.toList());
    }


    private ResourceResponse toResponse(HospitalResource resource){
       return ResourceResponse.builder()
                .id(resource.getId())
                .hospitalId(resource.getHospital().getId())
                .resourceType(resource.getResourceType())
                .availableCount(resource.getAvailableCount())
                .totalCount(resource.getTotalCount())
                .lastUpdatedAt(resource.getLastUpdatedAt())
                .version(resource.getVersion())
                .build();
    }
}
