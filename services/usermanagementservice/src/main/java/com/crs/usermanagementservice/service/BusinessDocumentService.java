package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.BusinessDocumentUploadResponse;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

import static com.crs.usermanagementservice.util.Constants.*;

/**
 * Service class responsible for handling business document uploads and verification
 * processes related to companies.
 * <p>
 * This service manages validation of company and admin access, creates or updates
 * business verifications, uploads license files, and sends email notifications
 * regarding verification status.
 */
@Service
@RequiredArgsConstructor
public class BusinessDocumentService {
    private static final Logger LOG = LoggerFactory.getLogger(BusinessDocumentService.class);

    private final CompanyService companyService;
    private final BusinessVerificationService businessVerificationService;
    private final EmailService emailService;
    private final LicenseUploadService documentUploadService;
    private final UserService userService;


    /**
     * Handles the upload of a business document (license) for a specified company.
     * Validates the requesting user's authorization, updates or creates the business
     * verification record, uploads the document file, updates company data, and sends
     * notification emails based on verification status.
     *
     * @param companyId    the ID of the company to which the document belongs
     * @param file         the multipart file representing the business document to upload
     * @param securityUser the authenticated user making the request
     * @return a response DTO containing details about the upload result and verification status
     * @throws ValidationException if the user is unauthorized or other validation checks fail
     */
    @Transactional
    public BusinessDocumentUploadResponse uploadBusinessDocument(Long companyId, MultipartFile file, SecurityUser securityUser) {
        LOG.info("Processing business document upload for company ID: {}", companyId);

        Company company = validateCompanyAndAdmin(companyId, securityUser);

        BusinessVerification verification = getOrCreateVerification(companyId, company);

        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        String documentUrl = documentUploadService.uploadLicenseFile(adminId, file);
        company.setBusinessRegDocumentUrl(documentUrl);
        companyService.save(company);

        sendEmailNotification(company, verification);

        LOG.info("Business document uploaded for company ID: {}. URL: {}, Status: {}, Attempts: {}",
                companyId, documentUrl, verification.getStatus(), verification.getAttempts());

        return new BusinessDocumentUploadResponse(
                companyId,
                documentUrl,
                verification.getStatus().toString(),
                verification.getAttempts()
        );
    }

    /**
     * Validates that the requesting user is authorized to access the specified company
     * and that they are the admin of that company.
     *
     * @param companyId    the ID of the company to validate
     * @param securityUser the authenticated user making the request
     * @return the validated Company entity
     * @throws ValidationException if the user is unauthorized or the company does not exist
     */
    private Company validateCompanyAndAdmin(Long companyId, SecurityUser securityUser) {
        if (!companyId.equals(securityUser.companyId())) {
            LOG.warn("Unauthorized access attempt by user {} for company ID: {}", securityUser.email(), companyId);
            throw new ValidationException(UNAUTHORIZED_ACCESS);
        }
        Company company = companyService.findById(companyId)
                .orElseThrow(() -> {
                    LOG.error("Company not found for ID: {}", companyId);
                    return new ValidationException(COMPANY_NOT_FOUND + companyId);
                });
        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        if (!company.getAdminid().equals(adminId)) {
            LOG.warn("Unauthorized access attempt by admin ID: {} for company ID: {}", adminId, companyId);
            throw new ValidationException(UNAUTHORIZED_ACCESS);
        }
        return company;
    }

    /**
     * Retrieves or creates a business verification record for the specified company.
     * If the verification does not exist, it creates a new one with a pending status.
     * If it exists and is rejected, it updates the status to pending and increments the attempt count.
     *
     * @param companyId the ID of the company for which to retrieve or create the verification
     * @param company   the Company entity associated with the verification
     * @return the BusinessVerification entity
     */
    private BusinessVerification getOrCreateVerification(Long companyId, Company company) {
        BusinessVerification verification = businessVerificationService.findByCompanyId(companyId);
        if (verification == null) {
            LOG.info("Creating new business verification for company ID: {}", companyId);
            verification = new BusinessVerification();
            verification.setCompany(company);
            verification.setStatus(Status.PENDING);
            verification.setAttempts(1);
            verification.setUpdatedAt(new Date());
        } else {
            validateVerificationForUpdate(verification);
            if (verification.getStatus() == Status.REJECTED) {
                int newAttempts = verification.getAttempts() == null ? 1 : verification.getAttempts() + 1;
                verification.setAttempts(newAttempts);
                verification.setStatus(Status.PENDING);
                verification.setUpdatedAt(new Date());
            }
        }
        businessVerificationService.save(verification);
        return verification;
    }

    /**
     * Validates the business verification record for updates.
     * Ensures that the verification is not already approved and checks the number of attempts.
     * If the maximum attempts are reached, it sends a final rejection email to the admin.
     *
     * @param verification the BusinessVerification entity to validate
     * @throws ValidationException if the verification is already approved or maximum attempts are reached
     */
    private void validateVerificationForUpdate(BusinessVerification verification) {
        Long companyId = verification.getCompany().getCompanyid();
        if (verification.getStatus() == Status.APPROVED) {
            LOG.warn("Attempt to update already approved verification for company ID: {}", companyId);
            throw new ValidationException(ALREADY_APPROVED);
        }

        int attempts = verification.getAttempts() == null ? 0 : verification.getAttempts();
        if (attempts >= MAX_VERIFICATION_ATTEMPTS && verification.getStatus() == Status.REJECTED) {
            LOG.warn("Maximum verification attempts reached for company ID: {}. Attempts: {}", companyId, attempts);
            String email = verification.getCompany().getAdminEmail();
            if (email != null) {
                emailService.sendHtmlEmail(email, BUSINESS_VERIFICATION_SUBJECT, BUSINESS_VERIFICATION_FINAL_REJECTION_TEMPLATE);
            }
            throw new ValidationException(MAX_ATTEMPTS_REACHED);
        }
    }

    /**
     * Sends an email notification to the company admin regarding the business verification status.
     * If the verification is pending, it sends a resubmission email.
     *
     * @param company      the Company entity associated with the verification
     * @param verification the BusinessVerification entity to check status
     */
    private void sendEmailNotification(Company company, BusinessVerification verification) {
        String email = company.getAdminEmail();
        if (email != null && verification.getStatus() == Status.PENDING) {
            emailService.sendHtmlEmail(email, BUSINESS_VERIFICATION_SUBJECT, BUSINESS_VERIFICATION_RESUBMISSION_TEMPLATE);
        }
    }
}
