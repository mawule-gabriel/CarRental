package com.crs.usermanagementservice.dto;

import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.enums.Status;
import lombok.Builder;

/**
 * Data Transfer Object for customer license information
 */
@Builder
public record CustomerLicenseDTO(
        Long customerlicenseid,
        Long userid,
        String email,
        String licenseNumber,
        String countryOfIssue,
        String licenseFileUrl,
        Status status
) {
    /**
     * Creates a CustomerLicenseDTO from a CustomerLicense entity and user email
     *
     * @param license The customer license entity
     * @param email The email of the user
     * @return A new CustomerLicenseDTO
     */
    public static CustomerLicenseDTO fromEntity(CustomerLicense license, String email) {
        return CustomerLicenseDTO.builder()
                .customerlicenseid(license.getCustomerlicenseid())
                .userid(license.getUserid())
                .email(email)
                .licenseNumber(license.getLicenseNumber())
                .countryOfIssue(license.getCountryOfIssue())
                .licenseFileUrl(license.getLicenseFileUrl())
                .status(license.getStatus())
                .build();
    }
}