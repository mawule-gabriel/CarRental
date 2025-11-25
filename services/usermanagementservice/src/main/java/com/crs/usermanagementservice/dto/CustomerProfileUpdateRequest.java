package com.crs.usermanagementservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO for updating customer profile information.
 */
public record CustomerProfileUpdateRequest(
        @NotBlank(message = "Full name is required")
        String fullName,

        @Pattern(regexp = "^\\+?\\d{10,15}$", message = "Invalid phone number format")
        String phoneNumber,
        String addressLabel,
        String country,
        String address,
        String stateProvince,
        String city,
        String zipCode
) {
}