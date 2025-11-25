package com.crs.vehicleservice.dto;

import com.crs.vehicleservice.enums.CarCategory;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

/** * DTO for Car response.
 * This record is used to transfer car data in API responses.
 */
@Builder
public record CarResponse(
        Long carId,
        Long outletId,
        String licensePlate,
        Double mileage,
        String status,
        int year,
        String color,
        String brand,
        String model,
        CarCategory category,
        BigDecimal dailyRate,
        String locationName,
        List<String> features,
        List<String> images,
        String transmission,
        String fuelType,
        Double averageRating,
        Integer reviewCount,
        int seats
) {

}
