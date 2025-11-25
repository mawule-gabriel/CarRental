package com.crs.usermanagementservice.dto;

public record LicenseVerificationResponse(

        Long licenseId,
        Long SubmittedUserId,
        String licenseNumber,
        String countryOfIssue,
        String status



) {
}
