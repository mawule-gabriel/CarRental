package com.crs.carrentalservice.requests;
import java.time.LocalDate;

public record CheckOutRequest (
        LocalDate startDate,
        LocalDate endDate,
        Long vehicleId

) {
}
