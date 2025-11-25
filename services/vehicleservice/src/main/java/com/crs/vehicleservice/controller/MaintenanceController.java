package com.crs.vehicleservice.controller;

import com.crs.vehicleservice.dto.CreateMaintenanceRequest;
import com.crs.vehicleservice.dto.MaintenanceResponse;
import com.crs.vehicleservice.dto.MaintenanceUpdateRequest;
import com.crs.vehicleservice.enums.MaintenanceStatus;
import com.crs.vehicleservice.security.SecurityUser;
import com.crs.vehicleservice.service.MaintenanceService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @PostMapping("/schedule")
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponse scheduleMaintenance(@RequestBody @Valid CreateMaintenanceRequest request,
                                                   @AuthenticationPrincipal SecurityUser securityUser) {
        return maintenanceService.scheduleMaintenance(request, securityUser);
    }

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @GetMapping("/my-maintenances")
    Page<MaintenanceResponse> findOutletMaintenances(
            @PageableDefault(sort = "scheduledDate", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return maintenanceService.findOutletMaintenances(pageable, securityUser);
    }

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @PostMapping("/{id}/cancel")
    MaintenanceResponse cancelMaintenance(@PathVariable Long id,
                                          @AuthenticationPrincipal SecurityUser securityUser) {
        return maintenanceService.cancelMaintenance(id, securityUser);
    }

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @PostMapping("/{id}/complete")
    MaintenanceResponse completeMaintenance(@PathVariable Long id,
                                            @AuthenticationPrincipal SecurityUser securityUser) {
        return maintenanceService.completeMaintenance(id, securityUser);
    }

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @PatchMapping("/{id}/update")
    @ResponseStatus(HttpStatus.OK)
    public MaintenanceResponse updateMaintenance(@PathVariable Long id, @RequestBody MaintenanceUpdateRequest request,
                                                 @AuthenticationPrincipal SecurityUser securityUser) {
        return maintenanceService.updateMaintenance(id, request, securityUser);
    }

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @GetMapping("/export/csv")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<InputStreamResource> exportCarsToCsv(HttpServletResponse response,
                                                               @AuthenticationPrincipal SecurityUser securityUser) {
        return maintenanceService.exportMaintenancesToCsv(response, securityUser);
    }

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    Page<MaintenanceResponse> getAllMaintenances(@PageableDefault(sort = "scheduledDate",
            direction = Sort.Direction.DESC) Pageable pageable,@AuthenticationPrincipal SecurityUser securityUser) {

        return maintenanceService.getAllMaintenances(pageable, securityUser);
    }


    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @GetMapping("/search/{searchParam}")
    @ResponseStatus(HttpStatus.OK)
    Page<MaintenanceResponse> getMaintenanceByVehicle(@PathVariable String searchParam,
                                                      @PageableDefault(sort = "scheduledDate",
                                                              direction = Sort.Direction.DESC) Pageable pageable,
                                                      @AuthenticationPrincipal SecurityUser securityUser) {

        return maintenanceService.searchMaintenance(searchParam, pageable, securityUser);
    }

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @GetMapping("/status/{status}")
    @ResponseStatus(HttpStatus.OK)
    Page<MaintenanceResponse> getByStatus(
            @PathVariable MaintenanceStatus status,
            @PageableDefault(sort = "scheduledDate", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal SecurityUser securityUser
    ) {

        return maintenanceService.getByStatus(status, pageable, securityUser);
    }


}
