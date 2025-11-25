package com.crs.usermanagementservice.dto;

/**
 * Data Transfer Object for customer details.
 * This DTO is used to transfer customer information including user ID, email, full name,
 * phone number, license number, country of issue, and license file URL.
 */
public record CustomerDetailsDTO(
        Long userid,
        String email,
        String fullName,
        String phoneNumber,
        String licenseNumber,
        String countryOfIssue,
        String licenseFileUrl
) {
}
