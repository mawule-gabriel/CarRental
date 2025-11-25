package com.crs.carrentalservice.requests;

import java.math.BigDecimal;

public record VehicleRequest(
        Long carId,
        Long outletId,
        String brand,
        String model,
        int year,
        String licensePlate,
        BigDecimal dailyRate,
        String imageUrl,
        String locationName
) {
}

