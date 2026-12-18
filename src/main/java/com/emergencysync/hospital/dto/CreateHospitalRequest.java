package com.emergencysync.hospital.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateHospitalRequest {
@NotBlank(message = "Name is required")
private String name;
    @NotBlank(message = "Registration number is required")
    private String registrationNo;
    @NotBlank(message = "Address is required")
private String address;

    @Email(message = "Invalid email address")
    private String email;
    @NotBlank(message = "City is required")
    private String city;
    @NotBlank(message = "Phone is required")
    private String phone;
@NotNull (message = "Latitude ia required")
    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    private Double latitude;
@NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    private Double longitude;

}
