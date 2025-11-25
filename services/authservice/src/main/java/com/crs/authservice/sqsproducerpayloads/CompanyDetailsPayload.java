package com.crs.authservice.sqsproducerpayloads;

public record CompanyDetailsPayload(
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
