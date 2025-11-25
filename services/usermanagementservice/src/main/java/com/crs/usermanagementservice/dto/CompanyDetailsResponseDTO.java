package com.crs.usermanagementservice.dto;

import com.crs.usermanagementservice.entity.Company;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Internal DTO with all company details including sensitive information.
 * For admin use only.
 */
public record CompanyDetailsResponseDTO(
        Long companyId,
        String name,
        String locationName,
        double latitude,
        double longitude,
        String contactInfo,
        String businessRegDocumentUrl,
        String logoUrl,
        Boolean verified,
        String adminEmail,

        Map<String, Object> rentalRequirements,
        Map<String, Object> insuranceAndCoverage,
        Map<String, Object> fuelPolicy,
        Map<String, Object> additionalFees,
        Map<String, Object> cancellationPolicy,
        Map<String, Object> operatingHours,
        BigDecimal taxRate,
        BigDecimal startPrice
) {
    public static CompanyDetailsResponseDTO fromCompany(Company company) {
        return new CompanyDetailsResponseDTO(
                company.getCompanyid(),
                company.getName(),
                company.getLocationName(),
                company.getLatitude(),
                company.getLongitude(),
                company.getContactInfo(),
                company.getBusinessRegDocumentUrl(),
                company.getLogoUrl(),
                company.getVerified(),
                company.getAdminEmail(),
                company.getRentalRequirements(),
                company.getInsuranceCoverage(),
                company.getFuelPolicy(),
                company.getAdditionalFees(),
                company.getCancellationPolicy(),
                company.getOperatingHours(),
                company.getTaxRate(),
                company.getStartPrice()
        );
    }
}