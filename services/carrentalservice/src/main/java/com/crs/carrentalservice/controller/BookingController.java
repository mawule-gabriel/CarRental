package com.crs.carrentalservice.controller;

import com.crs.carrentalservice.entity.VehicleBooking;
import com.crs.carrentalservice.requests.CheckOutRequest;
import com.crs.carrentalservice.response.EstimatedCostResponse;
import com.crs.carrentalservice.security.SecurityUser;
import com.crs.carrentalservice.service.booking.BookingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing vehicle bookings.
 * Exposes endpoints for estimating costs, initiating bookings, and retrieving booking information.
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("api/v1/bookings")
@Tag(name = "Booking Management", description = "Endpoints for vehicle bookings")
public class BookingController {

    private final BookingsService bookingsService;

    /**
     * Calculates the estimated cost for a vehicle rental based on the provided details.
     *
     * @param request The checkout request containing vehicle ID, start date, and end date.
     * @return A response entity containing the detailed estimated cost.
     */
    @PostMapping("/checkout/estimate")
    @Operation(summary = "Calculate Estimated Booking Cost", description = "Provides an estimated cost for a booking, including base cost, taxes, and potential discounts.")
    @ApiResponse(responseCode = "200", description = "Successfully calculated estimated cost.")
    @ApiResponse(responseCode = "400", description = "Invalid request data, e.g., end date is before start date.")
    @ApiResponse(responseCode = "404", description = "Vehicle with the specified ID not found.")
    public ResponseEntity<EstimatedCostResponse> checkout(@RequestBody CheckOutRequest request) {
        return ResponseEntity.ok().body(bookingsService.getEstimatedCost(request));
    }

    /**
     * Retrieves a list of all vehicle bookings in the system.
     * Note: In a real-world application, this should be paginated and restricted to authorized users (e.g., admins).
     *
     * @return A response entity containing a list of all vehicle bookings.
     */
    @GetMapping("/get/all")
    @Operation(summary = "Get All Bookings", description = "Retrieves a complete list of all bookings. Requires admin privileges.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved all bookings.")
    @SecurityRequirement(name = "bearerAuth") // Assuming you have bearer auth configured
    public ResponseEntity<List<VehicleBooking>> getAllBookings() {
        return ResponseEntity.ok().body(bookingsService.getAllBookings());
    }

    /**
     * Retrieves a single vehicle booking by its unique identifier.
     *
     * @param bookingId The unique ID of the booking to retrieve.
     * @return A response entity containing the requested vehicle booking.
     */
    @GetMapping("/get/single/{bookingId}")
    @Operation(summary = "Get a Single Booking by ID", description = "Retrieves detailed information for a specific booking using its ID.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the booking.")
    @ApiResponse(responseCode = "404", description = "Booking with the specified ID not found.")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<VehicleBooking> getSingleBooking(@PathVariable("bookingId") Long bookingId) {
        return ResponseEntity.ok().body(bookingsService.getSingleBooking(bookingId));
    }

    /**
     * Initiates a new booking process for the authenticated user.
     * This creates a pending booking record in the database.
     *
     * @param checkOutRequest The checkout request details.
     * @param securityUser    The currently authenticated user, injected by Spring Security.
     * @return A response entity indicating the booking was initiated successfully.
     */
    @PostMapping("/initiate")
    @Operation(summary = "Initiate a New Booking", description = "Creates a new booking with a 'PENDING' status for the authenticated user.")
    @ApiResponse(responseCode = "200", description = "Booking initiated successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid request data.")
    @ApiResponse(responseCode = "401", description = "User is not authenticated.")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> initiateBooking(
            @RequestBody CheckOutRequest checkOutRequest,
            @Parameter(hidden = true) @AuthenticationPrincipal SecurityUser securityUser) {
        bookingsService.initiateBooking(checkOutRequest, securityUser);
        return ResponseEntity.ok().build();
    }
}