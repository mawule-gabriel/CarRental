package com.crs.vehicleservice.dto;

import com.crs.vehicleservice.enums.CarCategory;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.enums.FuelType;
import com.crs.vehicleservice.enums.Transmission;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;
import org.hibernate.validator.constraints.Range;

import java.math.BigDecimal;
import java.util.List;


@Builder
public record CarUpdateRequest(Long outletId,

                               String brand,

                               @Range(min = 1900, max = 2025) Integer year,

                               String model,

                               String color,

                               String licensePlate,

                               @PositiveOrZero Double mileage,

                               FuelType fuelType,

                               CarCategory category,

                               Transmission transmission,

                               @Positive BigDecimal dailyRate,

                               String locationName,

                               String engine,

                               List<String> features,

                               CarStatus status


) {

}
