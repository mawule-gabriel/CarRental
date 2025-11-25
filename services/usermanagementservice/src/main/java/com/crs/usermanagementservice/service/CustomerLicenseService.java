package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CustomerLicenseDTO;
import com.crs.usermanagementservice.dto.LicenseUploadRequest;
import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.LicenseUploadException;
import com.crs.usermanagementservice.exception.UserNotFoundException;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.CustomerLicenseRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Handles operations related to uploading and managing customer licenses.
 */
@Service
@RequiredArgsConstructor
public class CustomerLicenseService {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerLicenseService.class);

    private final CustomerLicenseRepository customerLicenseRepository;
    private final UserService userService;
    private final EmailService emailService;
    private final LicenseUploadService licenseUploadService;

    /**
     * Uploads a license for a user, creating or updating the license record as necessary.
     *
     * @param userId        the ID of the user
     * @param uploadRequest the license upload request containing details
     * @param file          the license file to be uploaded
     * @return the saved or updated CustomerLicense entity
     */
    @Transactional
    public CustomerLicense uploadLicense(Long userId, LicenseUploadRequest uploadRequest, MultipartFile file) {
        User user = userService.findUserById(userId)
                .orElseThrow(() -> {
                    LOG.error("Attempted to upload license for non-existent user: {}", userId);
                    return new UserNotFoundException("User not found with ID: " + userId);
                });

        LOG.info("Processing license upload for user: {}", userId);

        if (file == null || file.isEmpty()) {
            LOG.error("No file provided for license upload for user: {}", userId);
            throw new IllegalArgumentException("License file must be provided");
        }

        String licenseUrl;
        try {
            licenseUrl = licenseUploadService.uploadLicenseFile(userId, file);
        } catch (Exception e) {
            throw new LicenseUploadException("Failed to upload license file for user: " + userId, e);
        }

        CustomerLicense existingLicense = customerLicenseRepository.findByUserid(userId);

        if (existingLicense != null) {
            LOG.info("User {} already has a license. Checking status before update.", userId);

            if (existingLicense.getStatus() == Status.APPROVED) {
                LOG.warn("User {} attempted to update an already approved license", userId);
                throw new ValidationException("Cannot update an already approved license");
            }

            existingLicense.setLicenseNumber(uploadRequest.licenseNumber());
            existingLicense.setCountryOfIssue(uploadRequest.countryOfIssue());
            existingLicense.setLicenseFileUrl(licenseUrl);
            existingLicense.setStatus(Status.PENDING);

            CustomerLicense updatedLicense = customerLicenseRepository.save(existingLicense);
            LOG.info("Successfully updated license for user: {}", userId);

            emailService.sendHtmlEmail(user.getEmail(),
                    "License Update Received",
                    "license-update-template");

            return updatedLicense;
        } else {
            LOG.info("Creating new license for user: {}", userId);
            CustomerLicense newLicense = new CustomerLicense();
            newLicense.setUserid(userId);
            newLicense.setStatus(Status.PENDING);
            newLicense.setLicenseNumber(uploadRequest.licenseNumber());
            newLicense.setCountryOfIssue(uploadRequest.countryOfIssue());
            newLicense.setLicenseFileUrl(licenseUrl);

            CustomerLicense savedLicense = customerLicenseRepository.save(newLicense);
            LOG.info("Successfully created new license for user: {}", userId);

            emailService.sendHtmlEmail(user.getEmail(),
                    "License Submission Received",
                    "license-submission-template");

            return savedLicense;
        }
    }

    /**
     * Retrieves all customer licenses with pagination.
     *
     * @param pageable the pagination information
     * @return a page of CustomerLicenseDTO objects
     */
    public Page<CustomerLicenseDTO> getAllLicenses(Pageable pageable) {
        LOG.info("Retrieving paginated customer licenses");
        return customerLicenseRepository.findAll(pageable)
                .map(license -> {
                    User user = userService.findUserById(license.getUserid())
                            .orElseThrow(() -> new UserNotFoundException(
                                    "User not found for license ID: " + license.getCustomerlicenseid()));
                    return CustomerLicenseDTO.fromEntity(license, user.getEmail());
                });
    }

    /**
     * Retrieves customer licenses by their status with pagination.
     *
     * @param status   the status of the licenses to retrieve
     * @param pageable the pagination information
     * @return a page of CustomerLicenseDTO objects with the specified status
     */
    public Page<CustomerLicenseDTO> getLicensesByStatus(Status status, Pageable pageable) {
        LOG.info("Retrieving paginated customer licenses with status: {}", status);
        return customerLicenseRepository.findByStatus(status, pageable)
                .map(license -> {
                    User user = userService.findUserById(license.getUserid())
                            .orElseThrow(() -> new UserNotFoundException(
                                    "User not found for license ID: " + license.getCustomerlicenseid()));
                    return CustomerLicenseDTO.fromEntity(license, user.getEmail());
                });
    }

    /**
     * Retrieves all customer licenses with pagination, using the security context of the user.
     *
     * @param page the page number
     * @param size the size of each page
     * @return a paginated list of CustomerLicenseDTO objects
     */
    public Page<CustomerLicenseDTO> getAllLicenses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return getAllLicenses(pageable);
    }

    /**
     * Retrieves customer licenses by their status with pagination, using the security context of the user.
     *
     * @param status the status of the licenses to retrieve
     * @param page   the page number
     * @param size   the size of each page
     * @return a paginated list of CustomerLicenseDTO objects with the specified status
     */
    public Page<CustomerLicenseDTO> getLicensesByStatus(Status status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return getLicensesByStatus(status, pageable);
    }

    /**
     * Retrieves all customer licenses with pagination, using the security context of the user.
     *
     * @param pageable      the pagination information
     * @param securityUser  the authenticated user
     * @return a paginated list of CustomerLicenseDTO objects
     */
    public Page<CustomerLicenseDTO> getAllLicenses(Pageable pageable, SecurityUser securityUser) {
        LOG.info("Retrieving paginated customer licenses by user: {}", securityUser.email());
        return getAllLicenses(pageable);
    }

    /**
     * Retrieves customer licenses by their status with pagination, using the security context of the user.
     *
     * @param status        the status of the licenses to retrieve
     * @param pageable      the pagination information
     * @param securityUser  the authenticated user
     * @return a paginated list of CustomerLicenseDTO objects with the specified status
     */
    public Page<CustomerLicenseDTO> getLicensesByStatus(Status status, Pageable pageable, SecurityUser securityUser) {
        LOG.info("Retrieving paginated customer licenses with status: {} by user: {}", status, securityUser.email());
        return getLicensesByStatus(status, pageable);
    }
}