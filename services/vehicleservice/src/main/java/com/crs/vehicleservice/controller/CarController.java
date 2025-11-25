package com.crs.vehicleservice.controller;

import com.crs.vehicleservice.dto.*;
import com.crs.vehicleservice.entity.Car;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.security.SecurityUser;
import com.crs.vehicleservice.service.CarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cars")
@Tag(name = "Car Management", description = "APIs for managing car inventory and operations")
public class CarController {

    private final CarService carService;

    @Operation(
            summary = "Retrieve all cars",
            description = "Fetches a paginated list of all available cars accessible to the authenticated user.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of cars",
                            content = @Content(schema = @Schema(implementation = Page.class)))
            }
    )
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public Page<CarResponse> getAllCars(@Parameter(hidden = true) Pageable pageable) {
        return carService.getAllCars(pageable);
    }

    @Operation(
            summary = "Retrieve cars in fleet",
            description = "Fetches a paginated list of cars in the fleet for fleet managers or business admins.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of fleet cars",
                            content = @Content(schema = @Schema(implementation = Page.class)))
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @GetMapping("/outlet/fleet")
    @ResponseStatus(HttpStatus.OK)
    public Page<Car> getAllCarsInFleet(@Parameter(hidden = true) Pageable pageable,
                                       @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.getAllCarsInFleet(pageable, securityUser);
    }

    @Operation(
            summary = "Retrieve cars in company",
            description = "Fetches a paginated list of cars in the company for business admins.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of company cars",
                            content = @Content(schema = @Schema(implementation = Page.class)))
            }
    )
    @PreAuthorize("hasAnyRole('BUSINESSADMIN')")
    @GetMapping("/company/fleet")
    @ResponseStatus(HttpStatus.OK)
    Page<CarResponse> getCompanyCarsForAdmin(@AuthenticationPrincipal SecurityUser securityUser, Pageable pageable) {
        return carService.getCompanyCarsForAdmin(securityUser, pageable);
    }

    @Operation(
            summary = "Retrieve cars by company ID",
            description = "Fetches a paginated list of cars for a specific company by its ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of company cars",
                            content = @Content(schema = @Schema(implementation = Page.class)))
            }
    )
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/company/{companyId}/fleet")
    Page<CarResponse> getCompanyCars(@PathVariable("companyId") Long companyId, Pageable pageable){
        return carService.getCompanyCars(companyId, pageable);
    }

    @Operation(
            summary = "Retrieve car by ID",
            description = "Fetches details of a specific car by its ID for authorized users.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved car details",
                            content = @Content(schema = @Schema(implementation = Car.class))),
                    @ApiResponse(responseCode = "404", description = "Car not found")
            }
    )
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Car getById(@Parameter(description = "ID of the car to retrieve") @PathVariable Long id,
                       @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.getCarById(id, securityUser);
    }

    @Operation(
            summary = "Register a new vehicle",
            description = "Registers a new vehicle with the provided details and images.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Vehicle successfully registered",
                            content = @Content(schema = @Schema(implementation = CarResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid input data")
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CarResponse registerVehicle(@Parameter(description = "Car registration details") @ModelAttribute @Valid CreateCarRequest createCarRequest,
                                       @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.registerVehicle(createCarRequest, securityUser);
    }


    @Operation(
            summary = "Business admin register a new vehicle",
            description = "Registers a new vehicle with the provided details and images to a specific outlet.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Vehicle successfully registered",
                            content = @Content(schema = @Schema(implementation = CarResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid input data")
            }
    )
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @PostMapping(value = "/register/admin", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CarResponse registerVehicleAdmin(@Parameter(description = "Car registration details") @ModelAttribute @Valid AdminCreateCarRequest createCarRequest,
                                            @Parameter(description = "Authenticated business admin details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.registerVehicleAdmin(createCarRequest, securityUser);
    }

    @Operation(
            summary = "Search cars by criteria",
            description = "Searches for cars based on specified criteria with pagination.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved search results",
                            content = @Content(schema = @Schema(implementation = Page.class)))
            }
    )
    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public Page<CarResponse> findCarByCriteria(@Parameter(description = "Search criteria for cars") @RequestBody SearchCriteria searchCriteria,
                                               @Parameter(hidden = true) Pageable pageable,
                                               @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.findByCriteria(searchCriteria, pageable, securityUser);
    }

    @Operation(
            summary = "Search companies by criteria",
            description = "Searches for companies that have cars matching the specified criteria with pagination.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of companies",
                            content = @Content(schema = @Schema(implementation = Page.class)))
            }
    )
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/search/companies")
    Page<CompanyPublicDetailsDTO> findCompaniesByCriteria(@RequestBody SearchCriteria searchCriteria,
                                                          Pageable pageable,
                                                          @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.findCompaniesByCriteria(searchCriteria, pageable, securityUser);
    }

    @Operation(
            summary = "Update car details",
            description = "Updates the details of an existing car by its ID.",
            responses = {
                    @ApiResponse(responseCode = "202", description = "Car details successfully updated",
                            content = @Content(schema = @Schema(implementation = CarResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid update data"),
                    @ApiResponse(responseCode = "404", description = "Car not found")
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN', 'SUPERADMIN')")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CarResponse updateCar(@Parameter(description = "ID of the car to update") @PathVariable Long id,
                                 @Parameter(description = "Updated car details") @RequestBody @Valid CarUpdateRequest updateCarRequest,
                                 @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.updateCar(id, updateCarRequest, securityUser);
    }

    @Operation(
            summary = "Retrieve cars by status",
            description = "Fetches a paginated list of cars based on their status.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of cars by status",
                            content = @Content(schema = @Schema(implementation = Page.class)))
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN', 'SUPERADMIN')")
    @GetMapping("/status/{status}")
    @ResponseStatus(HttpStatus.OK)
    public Page<CarResponse> findCarByStatus(@Parameter(description = "Status of the cars to retrieve") @PathVariable CarStatus status,
                                            @Parameter(hidden = true) Pageable pageable,
                                            @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.getCarByStatus(status, pageable, securityUser);
    }

    @Operation(
            summary = "Export cars to CSV",
            description = "Exports the list of cars to a CSV file for authorized users.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully exported cars to CSV",
                            content = @Content(mediaType = "text/csv"))
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @GetMapping("/export/csv")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<InputStreamResource> exportCarsToCsv(@Parameter(hidden = true) HttpServletResponse response,
                                                               @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.exportCarsToCsv(response, securityUser);
    }

    @Operation(
            summary = "Retrieve upcoming maintenance for a car",
            description = "Fetches a paginated list of upcoming maintenance tasks for a specific car.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved maintenance list",
                            content = @Content(schema = @Schema(implementation = Page.class)))
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN', 'CUSTOMER')")
    @GetMapping("/{id}/upcoming-maintenance")
    @ResponseStatus(HttpStatus.OK)
    public Page<MaintenanceResponse> findCarMaintenance(@Parameter(description = "ID of the car") @PathVariable Long id,
                                                        @Parameter(hidden = true) Pageable pageable,
                                                        @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.getUpcomingMaintenanceForCar(id, pageable, securityUser);
    }

    @Operation(
            summary = "Add images to a car",
            description = "Uploads images for a specific car.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Images successfully added to car",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid image data")
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @PostMapping("/{carId}/upload-images")
    @ResponseStatus(HttpStatus.OK)
    public GenericResponse addCarImages(@Parameter(description = "ID of the car") @PathVariable Long carId,
                                        @Parameter(description = "Image upload request") @Valid @ModelAttribute AddCarImagesRequest request,
                                        @Parameter(description = "Authenticated user details") SecurityUser securityUser) {
        return carService.addCarImages(carId, request, securityUser);
    }

    @Operation(
            summary = "Delete images from a car",
            description = "Deletes specified images from a car.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Images successfully deleted from car",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Car or images not found")
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @DeleteMapping("{id}/images")
    @ResponseStatus(HttpStatus.OK)
    public GenericResponse deleteCarImages(@Parameter(description = "ID of the car") @PathVariable Long id,
                                           @Parameter(description = "Image deletion request") @RequestBody DeleteImageRequest request,
                                           @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {
        return carService.deleteCarImages(id, request, securityUser);
    }

    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @GetMapping("/dashboard")
    @ResponseStatus(HttpStatus.OK)
    public AdminDashboardResponse fleetDashBoard(Pageable pageable,
                                                 @AuthenticationPrincipal SecurityUser securityUser,
                                                 @RequestParam("timeRange") String timeRange){
        return carService.getDashboardData(pageable, securityUser, timeRange );
    }

    @GetMapping("carInfo/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<BookingCarResponse> getSpecificCarInfoById(@Parameter(description = "ID of the car to retrieve") @PathVariable Long id,
                                                                     @Parameter(description = "Authenticated user details") @AuthenticationPrincipal SecurityUser securityUser) {

        return ResponseEntity.ok().body(carService.getSpecificCarInfoForBooking(id, securityUser));
    }



    @Operation(
            summary = "Delete a vehicle",
            description = "Deletes a vehicle by its ID.",
            responses = {
                    @ApiResponse(responseCode = "202", description = "Vehicle successfully deleted",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Vehicle not found")
            }
    )
    @PreAuthorize("hasAnyRole('FLEETMANAGER', 'BUSINESSADMIN')")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @GetMapping("/delete/{carId}")
    public GenericResponse deleteVehicle(@PathVariable("carId") Long carId, @AuthenticationPrincipal SecurityUser securityUser){
        return carService.deleteVehicle(carId, securityUser);
    
}
}