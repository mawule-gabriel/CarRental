package com.crs.usermanagementservice.dto;

import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.entity.Company;

import java.util.Date;

/**
 * Response DTO representing business verification details.
 *
 * @param businessVerificationId  the ID of the business verification record
 * @param status                  the verification status (e.g., "PENDING", "APPROVED")
 * @param companyId               the ID of the associated company
 * @param businessVerificationUrl URL of the uploaded business verification document
 * @param companyName             name of the company
 * @param logoUrl                 company logo URL
 * @param adminFullName           full name of the admin who submitted the verification
 * @param registrationDate        the date the verification was submitted
 */
public record BusinessVerificationResponse(
        Long businessVerificationId,
        String status,
        Long companyId,
        String businessVerificationUrl,
        String companyName,
        String logoUrl,
        String adminFullName,
        Date registrationDate
) {

    /**
     * Converts a {@link BusinessVerification} entity into a {@link BusinessVerificationResponse} DTO.
     *
     * @param verification the BusinessVerification entity
     * @return a populated BusinessVerificationResponse instance
     */
    public static BusinessVerificationResponse fromBusinessVerification(BusinessVerification verification) {
        Company company = verification.getCompany();
        return new BusinessVerificationResponse(
                verification.getBusinessverificationid(),
                verification.getStatus().toString(),
                company.getCompanyid(),
                company.getBusinessRegDocumentUrl(),
                company.getName(),
                company.getLogoUrl(),
                company.getAdminFullName(),
                verification.getCreatedAt()
        );
    }
}
