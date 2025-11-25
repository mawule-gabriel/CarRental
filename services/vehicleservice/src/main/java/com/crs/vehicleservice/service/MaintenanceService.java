package com.crs.vehicleservice.service;

import com.crs.vehicleservice.dto.CreateMaintenanceRequest;
import com.crs.vehicleservice.dto.MaintenanceResponse;
import com.crs.vehicleservice.dto.MaintenanceUpdateRequest;
import com.crs.vehicleservice.enums.MaintenanceStatus;
import com.crs.vehicleservice.security.SecurityUser;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface MaintenanceService {
    /**
     * Schedules a new maintenance record based on the provided request.
     *
     * @param request The maintenance request containing details for scheduling
     * @return MaintenanceResponse object with the scheduled maintenance details
     */
    MaintenanceResponse scheduleMaintenance(CreateMaintenanceRequest request, SecurityUser securityUser);

    /**
     * Retrieves a paginated list of maintenance records for the authenticated user's outlet.
     *
     * @param pageable The pagination information containing page number, size, and sorting details
     * @param securityUser The authentication object containing user details
     * @return A Page object containing MaintenanceResponse objects for the outlet's maintenance records
     */
    Page<MaintenanceResponse> findOutletMaintenances(Pageable pageable, SecurityUser securityUser);
    /**
     * Cancels an existing maintenance record.
     *
     * @param id The ID of the maintenance record to cancel
     * @return MaintenanceResponse object with the cancelled maintenance details
     */
    MaintenanceResponse cancelMaintenance(Long id, SecurityUser securityUser);

    /**
     * Marks a maintenance record as completed and updates the associated vehicle status
     *
     * @param id The ID of the maintenance record to complete
     * @return MaintenanceResponse object with the completed maintenance details
     */
    MaintenanceResponse completeMaintenance(Long id, SecurityUser securityUser);

    /**
     * Updates an existing maintenance record with new information.
     *
     * @param id The ID of the maintenance record to update
     * @param request The request containing updated maintenance details
     * @return MaintenanceResponse object with the updated maintenance details
     */
    MaintenanceResponse updateMaintenance(Long id, MaintenanceUpdateRequest request, SecurityUser securityUser);

    /**
     * Exports all maintenance records to a CSV file.
     *
     * @param response The HttpServletResponse object to write the CSV data to
     * @return ResponseEntity containing the CSV file as an InputStreamResource
     */
    ResponseEntity<InputStreamResource> exportMaintenancesToCsv(HttpServletResponse response, SecurityUser securityUser);

    /**
     * Retrieves a paginated list of all maintenance records.
     *
     * @param pageable The pagination information containing page number, size, and sorting details
     * @return A Page object containing MaintenanceResponse objects
     */
    Page<MaintenanceResponse> getAllMaintenances(Pageable pageable, SecurityUser securityUser);

    /**
     * Searches for maintenance records based on a vehicle identifier.
     *
     * @param searchParam  The vehicle identifier or search term to filter maintenance records
     * @param pageable The pagination information containing page number, size, and sorting details
     * @return A Page object containing MaintenanceResponse objects matching the search criteria
     */
    Page<MaintenanceResponse> searchMaintenance(String searchParam, Pageable pageable, SecurityUser securityUser);

    /**
     * Retrieves a paginated list of maintenance records filtered by their status.
     *
     * @param status   The maintenance status to filter by (e.g. SCHEDULED, COMPLETED, CANCELLED)
     * @param pageable The pagination information containing page number, size, and sorting details
     * @return A Page object containing MaintenanceResponse objects matching the specified status
     */
    Page<MaintenanceResponse> getByStatus(MaintenanceStatus status, Pageable pageable, SecurityUser securityUser);

}