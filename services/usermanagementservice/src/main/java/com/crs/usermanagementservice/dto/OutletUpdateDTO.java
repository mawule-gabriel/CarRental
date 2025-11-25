package com.crs.usermanagementservice.dto;

import jakarta.validation.constraints.Pattern;

/**
 * DTO for updating an outlet.
 * All fields are optional to allow partial updates.
 */
public record OutletUpdateDTO(
        String name,

        String locationName,

        Double latitude,

        Double longitude,

        @Pattern(regexp = "^\\+?\\d{10,15}$", message = "Invalid phone number format")
        String contactPhone,

        @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "Invalid email format")
        String outletEmail,

        String managerName,

        @Pattern(regexp = "^(ACTIVE|INACTIVE|MAINTENANCE)$", message = "Status must be ACTIVE, INACTIVE, or MAINTENANCE")
        String status

) {
}
