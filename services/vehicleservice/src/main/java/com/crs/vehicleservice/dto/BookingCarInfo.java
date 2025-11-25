package com.crs.vehicleservice.dto;

import java.math.BigDecimal;

public record BookingCarInfo(
        Long carId,
        Long outletId,
        String brand,
        String model,
        int year,
        String licensePLate,
        String locationName,
        BigDecimal dailyRate


) {
}
