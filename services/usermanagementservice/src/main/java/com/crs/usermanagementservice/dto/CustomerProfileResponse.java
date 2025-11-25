package com.crs.usermanagementservice.dto;

import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;

/**
 * Data Transfer Object for customer profile response
 * Contains user details and associated customer license information
 */
public record CustomerProfileResponse(
        Long userId,
        String email,
        String fullName,
        String phoneNumber,
        String profilePictureUrl,
        String addressLabel,
        String country,
        String address,
        String stateProvince,
        String city,
        String zipCode,
        CustomerLicenseInfo license
) {
    /**
     * Creates a CustomerProfileResponse from a User entity and an optional CustomerLicense.
     *
     * @param user    The user entity containing user details
     * @param license The customer license entity, can be null if no license is associated
     * @return A new CustomerProfileResponse containing user details and license information
     */
    public static CustomerProfileResponse fromUser(User user, CustomerLicense license) {
        CustomerLicenseInfo licenseInfo = (license != null) ?
                new CustomerLicenseInfo(
                        license.getLicenseNumber(),
                        license.getCountryOfIssue(),
                        license.getStatus()
                ) : null;

        return new CustomerProfileResponse(
                user.getUserid(),
                user.getEmail(),
                user.getFullName(),
                user.getPhoneNumber(),
                user.getProfilePictureUrl(),
                user.getAddressLabel(),
                user.getCountry(),
                user.getAddress(),
                user.getStateProvince(),
                user.getCity(),
                user.getZipCode(),
                licenseInfo
        );
    }

    /**
     * Record to hold customer license information
     */
    public record CustomerLicenseInfo(
            String licenseNumber,
            String countryOfIssue,
            Status status
    ) {
    }
}
