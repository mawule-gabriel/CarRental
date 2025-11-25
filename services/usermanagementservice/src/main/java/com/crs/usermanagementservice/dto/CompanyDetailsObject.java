package com.crs.usermanagementservice.dto;

/**
 * DTO representing detailed information about a company.
 *
 * @param userid                 the ID of the user who owns or manages the company
 * @param email                  the company's contact email
 * @param name                   the name of the company
 * @param country                the country where the company is located
 * @param logoUrl                URL of the company’s logo
 * @param businessRegDocumentUrl URL of the company’s business registration document
 * @param contactInfo            additional contact details (e.g., phone number)
 * @param longitude              longitude coordinate of the company's location
 * @param latitude               latitude coordinate of the company's location
 * @param adminName              full name of the admin associated with the company
 */
public record CompanyDetailsObject(
        Long userid,
        String email,
        String name,
        String country,
        String logoUrl,
        String businessRegDocumentUrl,
        String contactInfo,
        Double longitude,
        Double latitude,
        String adminName
) {
}

