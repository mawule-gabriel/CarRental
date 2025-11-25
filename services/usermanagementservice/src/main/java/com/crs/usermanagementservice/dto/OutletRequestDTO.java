package com.crs.usermanagementservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * DTO for creating an outlet.
 */
public record OutletRequestDTO(
        @NotBlank(message = "Outlet name is required")
        String name,

        @NotBlank(message = "Location name is required")
        String locationName,

        @NotNull(message = "Latitude is required")
        double latitude,

        @NotNull(message = "Longitude is required")
        double longitude,

        @NotBlank(message = "Contact phone is required")
        @Pattern(regexp = "^\\+?\\d{10,15}$", message = "Invalid phone number format")
        String contactPhone,

        @NotBlank(message = "Outlet email is required")
        @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "Invalid email format")
        String outletEmail,

        String managerName
) {
}
