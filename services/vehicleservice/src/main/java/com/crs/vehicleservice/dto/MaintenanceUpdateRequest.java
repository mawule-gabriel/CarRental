package com.crs.vehicleservice.dto;

import com.crs.vehicleservice.enums.MaintenanceStatus;

import java.time.LocalDate;

public record MaintenanceUpdateRequest(
        String assignedTo,
        LocalDate scheduledDate,
        String notes,
        MaintenanceStatus status
) {
}
