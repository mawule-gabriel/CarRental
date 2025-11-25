package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.*;
import com.crs.usermanagementservice.entity.*;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ProfilePictureUploadException;
import com.crs.usermanagementservice.exception.UserNotFoundException;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.exception.VerificationRequestDoesNotExistException;
import com.crs.usermanagementservice.repository.CustomerLicenseRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.crs.usermanagementservice.util.Constants.*;

/**
 * Service class responsible for managing user-related operations such as
 * business verification, customer license verification, company and outlet retrieval,
 * and notification publishing.
 */
@Service
@RequiredArgsConstructor
public class UserManagementService {
    private static final Logger LOG = LoggerFactory.getLogger(UserManagementService.class);

    private final BusinessVerificationService businessVerificationService;
    private final CustomerLicenseRepository customerLicenseRepository;
    private final CompanyService companyService;
    private final OutletService outletService;
    private final EmailService emailService;
    private final LicenseUploadService licenseUploadService;
    private final UserOutletService userOutletService;
    private final UserService userService;
    private final SqsProducer sqsProducer;
    private final CustomerLicenseService customerLicenseService;
    private final ProfilePictureService profilePictureService;

    /**
     * Checks if a business admin associated with the given company ID is verified.
     * If the user is not a superadmin and attempts to access another company, throws a validation exception.
     * Sends notification email if verification is not approved.
     *
     * @param companyId    the ID of the company to check verification status for
     * @param securityUser the currently authenticated user
     * @return true if the business admin is verified; false otherwise
     * @throws ValidationException if the user is unauthorized or verification record does not exist
     */
    public boolean isBusinessAdminVerified(Long companyId, SecurityUser securityUser) {
        if (securityUser.grantedAuthorities().stream().noneMatch(auth -> auth.getAuthority().equals("ROLE_SUPERADMIN"))
                && !companyId.equals(securityUser.companyId())) {
            LOG.warn("Unauthorized access attempt by user {} for company ID: {}", securityUser.email(), companyId);
            throw new ValidationException(UNAUTHORIZED_ACCESS);
        }
        BusinessVerification verification = businessVerificationService.findByCompanyId(companyId);
        if (verification == null) {
            throw new VerificationRequestDoesNotExistException("no matching record found");
        }
        boolean isVerified = verification.getStatus() == Status.APPROVED;
        var ownersEmail = verification.getCompany().getAdminEmail();
        if (!isVerified && ownersEmail != null) {
            LOG.warn("Business verification for user {} is not approved. Sending notification.", companyId);
            emailService.sendHtmlEmail(ownersEmail, BUSINESS_VERIFICATION_SUBJECT, BUSINESS_VERIFICATION_REJECTED_TEMPLATE);
        }
        return isVerified;
    }

    /**
     * Checks if a customer license for the given user ID is verified.
     * If the user is not a superadmin and attempts to access another user's license, throws a validation exception.
     * Sends notification email if the license is not approved.
     *
     * @param userId       the ID of the user to check license status for
     * @param securityUser the currently authenticated user
     * @return true if the customer license is verified; false otherwise
     * @throws ValidationException if the user is unauthorized or license record does not exist
     */
    public boolean isCustomerLicenseVerified(Long userId, SecurityUser securityUser) {
        if (securityUser.grantedAuthorities().stream().noneMatch(auth -> auth.getAuthority().equals("ROLE_SUPERADMIN"))) {
            Long authenticatedUserId = userService.findByEmail(securityUser.email()).getUserid();
            if (!userId.equals(authenticatedUserId)) {
                LOG.warn("Unauthorized access attempt by user {} for user ID: {}", securityUser.email(), userId);
                throw new ValidationException(UNAUTHORIZED_ACCESS);
            }
        }
        CustomerLicense license = customerLicenseRepository.findByUserid(userId);
        boolean isVerified = license != null && license.getStatus() == Status.APPROVED;
        if (!isVerified && securityUser.email() != null) {
            LOG.warn("Customer license for user {} is not approved. Sending notification.", userId);
            emailService.sendHtmlEmail(securityUser.email(), CUSTOMER_LICENSE_SUBJECT, CUSTOMER_LICENSE_REJECTED_TEMPLATE);
        }
        return isVerified;
    }

    /**
     * Verifies business documents for a given business verification ID.
     * If approved, updates the status to APPROVED and sends an approval email.
     * If rejected, updates the status to REJECTED and sends a rejection email.
     * Publishes company verification or customer license status change messages to SQS.
     *
     * @param businessVerificationId the ID of the business verification to verify
     * @param approve                true to approve, false to reject
     * @param securityUser           the currently authenticated user
     */
    @Transactional
    public void verifyBusinessDocuments(Long businessVerificationId, boolean approve, SecurityUser securityUser) {
        LOG.info("Verifying business documents for verification ID: {}, approve: {}, by user: {}",
                businessVerificationId, approve, securityUser.email());
        BusinessVerification verification = findBusinessVerificationById(businessVerificationId);
        verification.setStatus(approve ? Status.APPROVED : Status.REJECTED);
        verification.setUpdatedAt(new Date());

        BusinessVerification savedVerification = businessVerificationService.save(verification);
        String email = savedVerification.getCompany().getAdminEmail();

        if (approve) {
            emailService.sendHtmlEmail(email, BUSINESS_VERIFICATION_SUBJECT, BUSINESS_VERIFICATION_APPROVED_TEMPLATE);
            publishCompanyVerification(savedVerification.getCompany());
            LOG.info("Business verification approved for company ID: {}", savedVerification.getCompany().getCompanyid());
        } else {
            Integer attempts = verification.getAttempts();
            String template = (attempts != null && attempts >= MAX_VERIFICATION_ATTEMPTS) ?
                    BUSINESS_VERIFICATION_FINAL_REJECTION_TEMPLATE : BUSINESS_VERIFICATION_REJECTED_TEMPLATE;
            emailService.sendHtmlEmail(email, BUSINESS_VERIFICATION_SUBJECT, template);
            LOG.info("Business verification rejected for company ID: {}. Attempts: {}, Template: {}",
                    savedVerification.getCompany().getCompanyid(), attempts, template);
        }
    }

    /**
     * Verifies a customer license by updating its status to APPROVED or REJECTED.
     * Sends an email notification to the user associated with the license.
     * Publishes a message to SQS to notify other services of the status change.
     *
     * @param customerLicenseId the ID of the customer license to verify
     * @param approve           true to approve, false to reject
     * @param securityUser      the currently authenticated user
     */
    @Transactional
    public void verifyCustomerLicense(Long customerLicenseId, boolean approve, SecurityUser securityUser) {
        LOG.info("Verifying customer license ID: {}, approve: {}, by user: {}",
                customerLicenseId, approve, securityUser.email());
        CustomerLicense license = findCustomerLicenseById(customerLicenseId);
        Status previousStatus = license.getStatus();
        license.setStatus(approve ? Status.APPROVED : Status.REJECTED);
        CustomerLicense savedLicense = customerLicenseRepository.save(license);
        var user = findUserById(savedLicense.getUserid());
        emailService.sendHtmlEmail(user.getEmail(), CUSTOMER_LICENSE_SUBJECT,
                approve ? CUSTOMER_LICENSE_APPROVED_TEMPLATE : CUSTOMER_LICENSE_REJECTED_TEMPLATE);
        if (approve) {
            publishCustomerLicenseStatusChange(savedLicense.getUserid(), true);
        } else if (previousStatus == Status.APPROVED) {
            publishCustomerLicenseStatusChange(savedLicense.getUserid(), false);
        }
    }

    /**
     * Retrieves verified company details for the currently authenticated user.
     *
     * @param securityUser the currently authenticated user
     * @return CompanyDetailsResponseDTO containing company details
     * @throws ValidationException if the company ID is not found in the user context
     */
    public CompanyDetailsResponseDTO getVerifiedCompanyDetails(SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException("Company ID not found in user context");
        }
        return getVerifiedCompanyDetails(companyId, securityUser);
    }

    /**
     * Retrieves verified company details by company ID.
     *
     * @param companyId    the ID of the company to retrieve details for
     * @param securityUser the currently authenticated user
     * @return CompanyDetailsResponseDTO containing company details
     * @throws ValidationException if the company is not found or not verified
     */
    public CompanyDetailsResponseDTO getVerifiedCompanyDetails(Long companyId, SecurityUser securityUser) {
        Company company = findVerifiedCompanyById(companyId);
        return CompanyDetailsResponseDTO.fromCompany(company);
    }

    /**
     * Uploads a customer license for the currently authenticated user.
     *
     * @param licenseNumber  the license number to upload
     * @param countryOfIssue the country of issue for the license
     * @param file           the file containing the license data
     * @param securityUser   the currently authenticated user
     * @return CustomerLicense entity containing the uploaded license details
     */
    public CustomerLicense uploadLicense(String licenseNumber, String countryOfIssue, MultipartFile file, SecurityUser securityUser) {
        Long userId = userService.findByEmail(securityUser.email()).getUserid();
        LicenseUploadRequest uploadRequest = new LicenseUploadRequest(licenseNumber, countryOfIssue, null);
        return customerLicenseService.uploadLicense(userId, uploadRequest, file);
    }

    /**
     * Verifies that the company associated with the given company ID has a business verification record
     * and that it is approved.
     *
     * @param companyId the ID of the company to verify
     * @throws ValidationException if the business verification record is not found or not approved
     */
    private void verifyCompanyBusinessVerification(Long companyId) {
        BusinessVerification verification = businessVerificationService.findByCompanyId(companyId);
        if (verification == null) {
            throw new ValidationException(BUSINESS_VERIFICATION_NOT_FOUND);
        }
        if (verification.getStatus() != Status.APPROVED) {
            throw new ValidationException("Company not verified");
        }
    }

    /**
     * Retrieves a paginated list of companies.
     *
     * @param pageable the pagination information
     * @return a Page containing Company entities
     */
    public Page<Company> getCompanies(Pageable pageable) {
        LOG.info("Retrieving paginated companies");
        return companyService.findAll(pageable);
    }

    /**
     * Retrieves a paginated list of companies filtered by their verification status.
     *
     * @param status   the verification status to filter by
     * @param pageable the pagination information
     * @return a Page containing Company entities with the specified verification status
     */
    public Page<Company> getCompaniesByStatus(Status status, Pageable pageable) {
        LOG.info("Retrieving paginated companies with status: {}", status);
        return companyService.findByVerificationStatus(status, pageable);
    }

    /**
     * Retrieves a list of outlets associated with the employee identified by the given email.
     *
     * @param email the email of the employee
     * @return a list of CreatedOutletResponse containing outlet details
     */
    public List<CreatedOutletResponse> getOutletsByEmployeeEmail(String email) {
        User user = findUserByEmail(email);
        List<UserOutlet> userOutlets = userOutletService.findByUserId(user.getUserid());
        return userOutlets.stream().map(userOutlet -> {
            Outlet outlet = findOutletById(userOutlet.getOutletid());
            return new CreatedOutletResponse(
                    outlet.getOutletid(),
                    outlet.getName(),
                    outlet.getBranchCode(),
                    outlet.getLocationName(),
                    outlet.getLatitude(),
                    outlet.getLongitude(),
                    outlet.getContactPhone(),
                    outlet.getManagerName(),
                    outlet.getStatus(),
                    outlet.getOutletEmail()
            );
        }).toList();
    }

    /**
     * Publishes a message to SQS to notify the Reservation Service of a change in customer license status.
     *
     * @param userId   the ID of the user whose license status has changed
     * @param approved true if the license is approved, false if rejected
     */
    private void publishCustomerLicenseStatusChange(Long userId, boolean approved) {
        try {
            Map<String, Object> statusChangeMessage = Map.of("userId", userId, "approved", approved);
            sqsProducer.produce(CUSTOMER_LICENSE_APPROVAL_QUEUE, statusChangeMessage);
            LOG.info("Published customer license status change (approved={}) for user {} to Reservation Service", approved, userId);
        } catch (Exception e) {
            LOG.error("Failed to publish customer license status change to Reservation Service: {}", e.getMessage(), e);
        }
    }

    /**
     * Publishes a message to SQS to notify the Auth Service of a company verification.
     *
     * @param company the company for which verification is being published
     */
    private void publishCompanyVerification(Company company) {
        try {
            Map<String, Object> verificationMessage = Map.of(
                    "companyId", company.getCompanyid(),
                    "adminId", company.getAdminid()
            );
            sqsProducer.produce(COMPANY_VERIFICATION_QUEUE, verificationMessage);
            LOG.info("Published company verification for company {} with admin {} to Auth Service",
                    company.getCompanyid(), company.getAdminid());
        } catch (Exception e) {
            LOG.error("Failed to publish company verification to Auth Service: {}", e.getMessage(), e);
        }
    }

    /**
     * Retrieves a paginated list of companies with their details.
     *
     * @param page         the page number to retrieve
     * @param size         the number of companies per page
     * @param securityUser the currently authenticated user
     * @return a Page containing CompanyDetailsResponseDTO with company details
     */
    public Page<CompanyDetailsResponseDTO> getCompaniesWithDetails(int page, int size, SecurityUser securityUser) {
        LOG.info("Retrieving companies with details - page: {}, size: {}, by user: {}", page, size, securityUser.email());
        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companies = getCompanies(pageable);
        return companies.map(CompanyDetailsResponseDTO::fromCompany);
    }

    /**
     * Retrieves a paginated list of companies filtered by their verification status, with details.
     *
     * @param status       the verification status to filter by
     * @param page         the page number to retrieve
     * @param size         the number of companies per page
     * @param securityUser the currently authenticated user
     * @return a Page containing CompanyDetailsResponseDTO with company details
     */
    public Page<CompanyDetailsResponseDTO> getCompaniesByStatusWithDetails(Status status, int page, int size, SecurityUser securityUser) {
        LOG.info("Retrieving companies with details by status: {} - page: {}, size: {}, by user: {}",
                status, page, size, securityUser.email());
        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companies = getCompaniesByStatus(status, pageable);
        return companies.map(CompanyDetailsResponseDTO::fromCompany);
    }

    /**
     * Retrieves a company by its ID and verifies its business verification status.
     *
     * @param companyId the ID of the company to retrieve
     * @return the Company entity if found and verified
     * @throws ValidationException if the company is not found or not verified
     */
    private Company findCompanyById(Long companyId) {
        return companyService.findById(companyId)
                .orElseThrow(() -> new ValidationException(COMPANY_NOT_FOUND));
    }

    /**
     * Finds a business verification record by its ID.
     *
     * @param businessVerificationId the ID of the business verification to find
     * @return the BusinessVerification entity if found
     * @throws ValidationException if the business verification is not found
     */
    private BusinessVerification findBusinessVerificationById(Long businessVerificationId) {
        return businessVerificationService.findById(businessVerificationId)
                .orElseThrow(() -> new ValidationException(BUSINESS_VERIFICATION_NOT_FOUND));
    }

    /**
     * Finds a customer license by its ID.
     *
     * @param customerLicenseId the ID of the customer license to find
     * @return the CustomerLicense entity if found
     * @throws ValidationException if the customer license is not found
     */
    private CustomerLicense findCustomerLicenseById(Long customerLicenseId) {
        return customerLicenseRepository.findById(customerLicenseId)
                .orElseThrow(() -> new ValidationException(CUSTOMER_LICENSE_NOT_FOUND));
    }

    /**
     * Finds a user by their ID.
     *
     * @param userId the ID of the user to find
     * @return the User entity if found
     * @throws UserNotFoundException if the user is not found
     */
    private User findUserById(Long userId) {
        return userService.findUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_FOUND));
    }

    /**
     * Finds a user by their email address.
     *
     * @param email the email address of the user to find
     * @return the User entity if found
     * @throws UserNotFoundException if the user is not found
     */
    private User findUserByEmail(String email) {
        User user = userService.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException(USER_NOT_FOUND_BY_EMAIL);
        }
        return user;
    }

    /**
     * Finds an outlet by its ID.
     *
     * @param outletId the ID of the outlet to find
     * @return the Outlet entity if found
     * @throws ValidationException if the outlet is not found
     */
    private Outlet findOutletById(Long outletId) {
        return outletService.findById(outletId)
                .orElseThrow(() -> new ValidationException("Outlet not found"));
    }

    /**
     * Finds a verified company by its ID.
     * This method retrieves the company and verifies its business verification status.
     *
     * @param companyId the ID of the company to find
     * @return the verified Company entity
     * @throws ValidationException if the company is not found or not verified
     */
    private Company findVerifiedCompanyById(Long companyId) {
        Company company = findCompanyById(companyId);
        verifyCompanyBusinessVerification(companyId);
        return company;
    }

    /**
     * Retrieves the customer profile for the currently authenticated user.
     *
     * @param securityUser the currently authenticated user
     * @return CustomerProfileResponse containing user and license details
     */
    public CustomerProfileResponse getCustomerProfile(SecurityUser securityUser) {
        User user = userService.findByEmail(securityUser.email());
        CustomerLicense license = customerLicenseRepository.findByUserid(user.getUserid());
        return CustomerProfileResponse.fromUser(user, license);
    }

    /**
     * Updates the customer profile with the provided details.
     *
     * @param request      the request containing updated profile information
     * @param securityUser the currently authenticated user
     * @return CustomerProfileResponse containing updated user and license details
     */
    @Transactional
    public CustomerProfileResponse updateCustomerProfile(CustomerProfileUpdateRequest request, SecurityUser securityUser) {
        User user = userService.findByEmail(securityUser.email());

        user.setFullName(request.fullName());
        user.setPhoneNumber(request.phoneNumber());
        user.setAddressLabel(request.addressLabel());
        user.setCountry(request.country());
        user.setAddress(request.address());
        user.setStateProvince(request.stateProvince());
        user.setCity(request.city());
        user.setZipCode(request.zipCode());

        userService.save(user);

        CustomerLicense license = customerLicenseRepository.findByUserid(user.getUserid());
        return CustomerProfileResponse.fromUser(user, license);
    }

    /**
     * Updates the profile picture for the currently authenticated user.
     *
     * @param file         the new profile picture file
     * @param securityUser the currently authenticated user
     * @return CustomerProfileResponse containing updated user and license details
     */
    @Transactional
    public CustomerProfileResponse updateProfilePicture(MultipartFile file, SecurityUser securityUser) {
        User user = userService.findByEmail(securityUser.email());

        try {
            String profilePictureUrl = profilePictureService.uploadProfilePicture(user.getUserid(), file);
            user.setProfilePictureUrl(profilePictureUrl);
            userService.save(user);

            CustomerLicense license = customerLicenseRepository.findByUserid(user.getUserid());
            return CustomerProfileResponse.fromUser(user, license);
        } catch (IOException | IllegalArgumentException e) {
            throw new ProfilePictureUploadException("Failed to update profile picture for user " + user.getUserid(), e);
        }
    }

}
