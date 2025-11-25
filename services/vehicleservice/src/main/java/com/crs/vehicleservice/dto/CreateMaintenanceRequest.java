package com.crs.vehicleservice.dto;

import com.crs.vehicleservice.enums.MaintenanceType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.crs.vehicleservice.util.CustomMessages.*;

public record CreateMaintenanceRequest(
        @NotNull(message = NOT_NULL_MSG)
        Long carId,

        @NotNull(message = NOT_NULL_MSG)
        MaintenanceType maintenanceType,

        @NotBlank(message = NOT_BLANK_MSG)
        String description,

        @NotBlank(message = NOT_BLANK_MSG)
        String assignedTo,

        @NotNull(message = NOT_NULL_MSG)
        @FutureOrPresent(message = INVALID_DATE)
        LocalDate scheduledDate,

        @NotNull(message = NOT_NULL_MSG)
        BigDecimal cost,

        String notes
) {
}