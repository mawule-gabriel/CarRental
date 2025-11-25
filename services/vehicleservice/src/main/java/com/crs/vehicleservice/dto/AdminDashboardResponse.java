package com.crs.vehicleservice.dto;

import com.crs.vehicleservice.entity.Maintenance;
import org.springframework.data.domain.Page;

import java.util.List;

public record AdminDashboardResponse(
        int totalCars,
        int availableCars,
        int carsInMaintenance,
        int rentedCars,
        List<MaintenanceCountView> totalMaintenancesOverTimePeriod,
        Page<Maintenance> upcomingMaintenanceDetails
) {
}
