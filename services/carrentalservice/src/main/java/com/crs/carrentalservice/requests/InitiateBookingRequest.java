package com.crs.carrentalservice.requests;

import java.time.LocalDate;

public record InitiateBookingRequest(
        Long vehicleId,
        LocalDate startDate,
        LocalDate endDate

) {

}
