package com.crs.vehicleservice.service;

import com.crs.vehicleservice.dto.*;
import com.crs.vehicleservice.entity.Car;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.security.SecurityUser;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

/**
 * Service interface for managing car-related operations.
 * This interface defines methods for CRUD operations, searching, and exporting car data.
 * @author Edem
 */
public interface CarService {
    /**
     * Retrieves all cars with pagination support
     * @param pageable pagination information
     * @return Page of CarSummary objects containing basic car information
     */
    Page<CarResponse> getAllCars(Pageable pageable);

    /**
     * Retrieves all cars in an outlet fleet with pagination support
     * @param pageable pagination information
     * @return Page of Car entities containing complete car information
     */
    Page<Car> getAllCarsInFleet(Pageable pageable, SecurityUser securityUser);

    /**
     * Retrieves all cars in a specific outlet with pagination support
     * @param securityUser security context containing the companyId of the logged in admin
     * @param pageable pagination information
     * @return Page of CarResponse objects containing car information for the specified outlet
     */
    Page<CarResponse> getCompanyCarsForAdmin(SecurityUser securityUser, Pageable pageable);

    /**
     * Retrieves all cars in a specific company's outlets
     * @param companyId unique identifier of the company
     * @return Page of CarResponse objects containing car information for the specified company
     */
    Page<CarResponse> getCompanyCars(Long companyId, Pageable pageable);

    /**
     * Retrieves a specific car by its ID
     * @param id unique identifier of the car
     * @return Car entity with complete car information
     */
    Car getCarById(Long id, SecurityUser securityUser);


    BookingCarResponse getSpecificCarInfoForBooking(Long id, SecurityUser securityUser);

    /**
     * Creates a new car record
     * @param createCarRequest DTO containing car creation details
     * @return CarResponse containing the created car information
     */
    CarResponse registerVehicle (CreateCarRequest createCarRequest, SecurityUser securityUser);

    /**
     * Searches for cars based on specified criteria with pagination
     * @param searchCriteria criteria to filter cars
     * @param pageable pagination information
     * @return Page of CarResponse objects matching the search criteria
     */
    Page<CarResponse> findByCriteria(SearchCriteria searchCriteria, Pageable pageable, SecurityUser securityUser);


    /**
     * Finds companies that have cars that match the search criteria and returns public details
     * @return Page of CompanyPublicDetailsDTO containing public information about companies
     */
    Page<CompanyPublicDetailsDTO> findCompaniesByCriteria(SearchCriteria searchCriteria, Pageable pageable, SecurityUser securityUser);

    /**
     * Updates an existing car's information
     * @param id unique identifier of the car to update
     * @param updateCarRequest DTO containing car update details
     * @return CarResponse containing the updated car information
     */
    CarResponse updateCar(Long id, CarUpdateRequest updateCarRequest, SecurityUser securityUser);

    /**
     * Retrieves cars filtered by their status with pagination
     * @param status status to filter cars by
     * @param pageable pagination information
     * @return Page of CarSummary objects with the specified status
     */
    Page<CarResponse> getCarByStatus(CarStatus status, Pageable pageable, SecurityUser securityUser);

    /**
     * Exports car data to a CSV file
     * @param response HTTP response to write the CSV to
     * @return ResponseEntity containing the CSV file as an InputStreamResource
     */
    ResponseEntity<InputStreamResource> exportCarsToCsv(HttpServletResponse response, SecurityUser securityUser);

    /**
     * Retrieves upcoming maintenance records for a specific car
     * @param carId unique identifier of the car
     * @param pageable pagination information
     * @return Page of MaintenanceResponse objects containing maintenance details
     */
    Page<MaintenanceResponse> getUpcomingMaintenanceForCar(Long carId, Pageable pageable, SecurityUser securityUser);

    /**
     * Adds images to a specific car
     * @param carId unique identifier of the car
     * @param addCarImagesRequest DTO containing image details to be added
     * @param securityUser authentication information of the user
     * @return GenericResponse indicating the result of the operation
     */
    GenericResponse addCarImages(Long carId, AddCarImagesRequest addCarImagesRequest,SecurityUser securityUser);

    /**
     * Deletes images associated with a specific car
     * @param id unique identifier of the car
     * @param request DTO containing details of the images to delete
     * @return GenericResponse indicating the result of the deletion operation
     */
    GenericResponse deleteCarImages(Long id, DeleteImageRequest request, SecurityUser securityUser);

    /**
     * Retrieves dashboard data including fleet overview and maintenance statistics.
     * @param pageable pagination information
     * @param securityUser authenticated user details
     * @return DashboardResponse containing aggregated data over time
     */
    AdminDashboardResponse getDashboardData(Pageable pageable, SecurityUser securityUser, String timeRange);

    /**
     * Deletes a car from the fleet
     * @param carId unique identifier for the particular
     * @param securityUser authenticated user
     * @return GenericResponse indicating the result of the deletion operation
     */
    GenericResponse deleteVehicle(Long carId, SecurityUser securityUser);


    /**
     * Admin registers a new vehicle with the provided details and images to a specific outlet.
     * @param adminCreateCarRequest DTO containing car registration details
     * @param securityUser authenticated user details
     * @return CarResponse containing the registered vehicle information
     */
    CarResponse registerVehicleAdmin(AdminCreateCarRequest adminCreateCarRequest, SecurityUser securityUser);
}
