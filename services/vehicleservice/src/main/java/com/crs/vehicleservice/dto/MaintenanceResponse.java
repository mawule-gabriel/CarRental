package com.crs.vehicleservice.dto;

import com.crs.vehicleservice.enums.MaintenanceStatus;
import com.crs.vehicleservice.enums.MaintenanceType;
import lombok.Builder;

import java.time.LocalDate;

/**
 * DTO for Maintenance response.
 * This record is used to transfer maintenance data in API responses.
 */
@Builder
public record MaintenanceResponse(
        Long id,
        MaintenanceType maintenanceType,
        String vehicle,
        LocalDate scheduledDate,
        String assignedTo,
        String notes,
        MaintenanceStatus status
) {
}
