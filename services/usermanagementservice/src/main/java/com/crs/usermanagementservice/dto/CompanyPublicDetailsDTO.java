package com.crs.usermanagementservice.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Public-facing DTO with only information that should be visible to customers.
 * Excludes sensitive business information.
 */

@Builder
public record CompanyPublicDetailsDTO(
        Long companyId,
        String name,
        String locationName,
        double latitude,
        double longitude,
        String contactInfo,
        String logoUrl,

        Map<String, Object> rentalRequirements,
        Map<String, Object> insuranceAndCoverage,
        Map<String, Object> fuelPolicy,
        Map<String, Object> additionalFees,
        Map<String, Object> cancellationPolicy,
        Map<String, Object> operatingHours,
        BigDecimal taxRate,
        BigDecimal startPrice,
        Integer reviewCount,
        Double averageRating,
        Double newPrice,
        Double discount,
        String specialOffer) {

}