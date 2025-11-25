package com.crs.usermanagementservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.Map;

public record CompanyPoliciesDTO(
        Map<String, Object> rentalRequirements,
        Map<String, Object> insuranceAndCoverage,
        Map<String, Object> fuelPolicy,
        Map<String, Object> additionalFees,
        Map<String, Object> cancellationPolicy,
        Map<String, Object> operatingHours,

        @NotNull
        @DecimalMin(value = "0.0")
        @DecimalMax(value = "100.0")
        BigDecimal taxRate,

        @NotNull
        @PositiveOrZero
        BigDecimal startPrice
) {
}