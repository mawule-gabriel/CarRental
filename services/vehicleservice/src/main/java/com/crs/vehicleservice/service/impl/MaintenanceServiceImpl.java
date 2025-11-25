package com.crs.vehicleservice.service.impl;

import com.crs.vehicleservice.dto.CarUpdateRequest;
import com.crs.vehicleservice.dto.CreateMaintenanceRequest;
import com.crs.vehicleservice.dto.MaintenanceResponse;
import com.crs.vehicleservice.dto.MaintenanceUpdateRequest;
import com.crs.vehicleservice.entity.Car;
import com.crs.vehicleservice.entity.Maintenance;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.enums.MaintenanceStatus;
import com.crs.vehicleservice.exception.InternalServerErrorException;
import com.crs.vehicleservice.exception.UnauthorizedException;
import com.crs.vehicleservice.repository.MaintenanceRepository;
import com.crs.vehicleservice.security.SecurityUser;
import com.crs.vehicleservice.service.CarService;
import com.crs.vehicleservice.service.MaintenanceService;
import com.opencsv.CSVWriter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.List;

import static com.crs.vehicleservice.enums.CarStatus.AVAILABLE;
import static com.crs.vehicleservice.util.CustomMessages.MAINTENANCE_NOT_FOUND;
import static com.crs.vehicleservice.util.CustomMessages.RESTRICTED_ACTION;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final CarService carService;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public MaintenanceResponse scheduleMaintenance(CreateMaintenanceRequest request,SecurityUser securityUser) {
        Long outletId = securityUser.outletId();
        Car car = carService.getCarById(request.carId(), securityUser);

        if (!car.getOutletId().equals(outletId)) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }

        Maintenance maintenance = Maintenance.builder()
                .car(car)
                .outletId(car.getOutletId())
                .maintenanceType(request.maintenanceType())
                .description(request.description())
                .assignedTo(request.assignedTo())
                .vehicle(car.getName())
                .status(MaintenanceStatus.UPCOMING)
                .scheduledDate(request.scheduledDate())
                .cost(request.cost())
                .notes(request.notes())
                .build();

        Maintenance saved = maintenanceRepository.save(maintenance);

        return buildMaintenanceResponse(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<MaintenanceResponse> findOutletMaintenances(Pageable pageable,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        return maintenanceRepository.findMaintenancesByOutletId(userOutlet, pageable)
                .map(this::buildMaintenanceResponse);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public MaintenanceResponse cancelMaintenance(Long maintenanceId,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        Maintenance maintenance = maintenanceRepository.findById(maintenanceId).orElseThrow(() -> new IllegalArgumentException(MAINTENANCE_NOT_FOUND));
        if (!maintenance.getCar().getOutletId().equals(userOutlet)) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }
        maintenance.setStatus(MaintenanceStatus.CANCELLED);
        maintenanceRepository.save(maintenance);
        return buildMaintenanceResponse(maintenance);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public MaintenanceResponse completeMaintenance(Long maintenanceId,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        Maintenance maintenance = maintenanceRepository.findById(maintenanceId).orElseThrow(() -> new IllegalArgumentException(MAINTENANCE_NOT_FOUND));

        if (!maintenance.getCar().getOutletId().equals(userOutlet)) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }

        Car car = carService.getCarById(maintenance.getCar().getCarId(), securityUser);
        maintenance.setStatus(MaintenanceStatus.COMPLETED);

        var request = CarUpdateRequest.builder().status(AVAILABLE).build();
        carService.updateCar(car.getCarId(), request, securityUser);

        maintenanceRepository.save(maintenance);
        return buildMaintenanceResponse(maintenance);
    }

    /**
     * {@inheritDoc}
     */
    public MaintenanceResponse updateMaintenance(Long maintenanceId, MaintenanceUpdateRequest request,
                                                SecurityUser securityUser) {
        Maintenance maintenance = maintenanceRepository.findById(maintenanceId)
                .orElseThrow(() -> new IllegalArgumentException(MAINTENANCE_NOT_FOUND));

        Long userOutlet = securityUser.outletId();

        if (!maintenance.getCar().getOutletId().equals(userOutlet)) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }

        return buildMaintenanceResponse(updateMaintenanceDetails(maintenanceId, request));
    }


    private Maintenance updateMaintenanceDetails(Long maintenanceId, MaintenanceUpdateRequest request) {
        Maintenance maintenance = maintenanceRepository.findById(maintenanceId)
                .orElseThrow(() -> new IllegalArgumentException(MAINTENANCE_NOT_FOUND));

        if (request.assignedTo() != null && !request.assignedTo().isEmpty()) {
            maintenance.setAssignedTo(request.assignedTo());
        }

        if (request.status() != null) {
            maintenance.setStatus(request.status());
        }

        if (request.scheduledDate() != null) {
            maintenance.setScheduledDate(request.scheduledDate());
        }

        if (request.notes() != null && !request.notes().isEmpty()) {
            maintenance.setNotes(request.notes());
        }

        if (request.scheduledDate() != null) {
            maintenance.setStatus(request.status());
        }

        return maintenanceRepository.save(maintenance);
    }

    private MaintenanceResponse buildMaintenanceResponse(Maintenance maintenance) {
        return MaintenanceResponse.builder()
                .id(maintenance.getMaintenanceId())
                .assignedTo(maintenance.getAssignedTo())
                .vehicle(maintenance.getVehicle())
                .status(maintenance.getStatus())
                .scheduledDate(maintenance.getScheduledDate())
                .maintenanceType(maintenance.getMaintenanceType())
                .notes(maintenance.getNotes())
                .build();
    }


    /**
     * Scheduled task to update car status for maintenance at midnight every day.
     * It checks for all maintenance records scheduled for today and updates the car status accordingly.
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void updateCarStatusForMaintenance() {
        LocalDate today = LocalDate.now();
        maintenanceRepository.findAllUpcomingByScheduledDate(today)

                .forEach(maintenance -> {
                    Car car = maintenance.getCar();

                    if (CarStatus.RENTED.equals(car.getStatus())) {
                        maintenance.setStatus(MaintenanceStatus.PENDING);
                        maintenanceRepository.save(maintenance);
                    }

                    if (CarStatus.IN_MAINTENANCE.equals(car.getStatus())) {
                        maintenance.setStatus(MaintenanceStatus.IN_PROGRESS);
                        maintenanceRepository.save(maintenance);
                    }

                    if (!CarStatus.IN_MAINTENANCE.equals(car.getStatus()) && !CarStatus.RENTED.equals(car.getStatus())) {
                        maintenance.setStatus(MaintenanceStatus.IN_PROGRESS);
                        maintenanceRepository.save(maintenance);
                        CarUpdateRequest carUpdateRequest = CarUpdateRequest.builder()
                                .status(CarStatus.IN_MAINTENANCE)
                                .build();
                        carService.updateCar(car.getCarId(), carUpdateRequest, null);
                    }


                });

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseEntity<InputStreamResource> exportMaintenancesToCsv(HttpServletResponse response,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        try {
            List<Maintenance> maintenances = maintenanceRepository.findMaintenancesByOutletId(userOutlet, Pageable.unpaged()).getContent();
            String csvContent = generateCsvContent(maintenances);
            ByteArrayInputStream in = new ByteArrayInputStream(csvContent.getBytes());

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=maintenances_" + System.currentTimeMillis() + ".csv");
            headers.add("Content-Type", "text/csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body(new InputStreamResource(in));
        } catch (Exception e) {
            throw new InternalServerErrorException(e.getMessage());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<MaintenanceResponse> getAllMaintenances(Pageable pageable,SecurityUser securityUser) {
        return maintenanceRepository.findAll(pageable).map(this::buildMaintenanceResponse);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<MaintenanceResponse> searchMaintenance(String searchParam, Pageable pageable,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        return maintenanceRepository.searchMaintenance(searchParam,userOutlet, pageable).map(this::buildMaintenanceResponse);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<MaintenanceResponse> getByStatus(MaintenanceStatus status, Pageable pageable,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        return maintenanceRepository.findMaintenanceByOutletIdAndStatus(status,userOutlet, pageable).map(this::buildMaintenanceResponse);
    }

    private String generateCsvContent(List<Maintenance> maintenances) {
        StringWriter writer = new StringWriter();
        CSVWriter csvWriter = new CSVWriter(writer,
                com.opencsv.ICSVWriter.DEFAULT_SEPARATOR,
                com.opencsv.ICSVWriter.DEFAULT_QUOTE_CHARACTER,
                com.opencsv.ICSVWriter.DEFAULT_ESCAPE_CHARACTER,
                com.opencsv.ICSVWriter.DEFAULT_LINE_END);

        String[] header = {"maintenance_id", "car_id", "maintenance_type", "description", "assigned_to", "status",
                "scheduled_date", "cost", "notes", "created_at", "updated_at", "deleted_at"};
        csvWriter.writeNext(header);

        for (Maintenance maintenance : maintenances) {
            String[] data = buildMaintenanceData(maintenance);
            csvWriter.writeNext(data);
        }

        return writer.toString();
    }

    private String[] buildMaintenanceData(Maintenance maintenance) {
        return new String[]{
                String.valueOf(maintenance.getMaintenanceId()),
                maintenance.getMaintenanceType() != null ? maintenance.getMaintenanceType().toString() : "",
                getOrDefault(maintenance.getDescription()),
                getOrDefault(maintenance.getAssignedTo()),
                maintenance.getStatus() != null ? maintenance.getStatus().toString() : "",
                maintenance.getScheduledDate() != null ? maintenance.getScheduledDate().toString() : "",
                maintenance.getCost() != null ? maintenance.getCost().toString() : "",
                getOrDefault(maintenance.getNotes()),
                maintenance.getCreatedAt() != null ? maintenance.getCreatedAt().toString() : "",
                maintenance.getUpdatedAt() != null ? maintenance.getUpdatedAt().toString() : "",
                maintenance.getDeletedAt() != null ? maintenance.getDeletedAt().toString() : ""
        };
    }

    private String getOrDefault(String value) {
        return value != null ? value : "";
    }
    
}