package com.crs.vehicleservice.dto;

import java.math.BigDecimal;

public record BookingCarResponse(
        Long carId,
        Long outletId,
        String brand,
        String model,
        int year,
        String licensePLate,
        BigDecimal dailyRate,
        String imageUrl,
        String locationName
) {
}

