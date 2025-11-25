package com.crs.usermanagementservice.service.impl;

import com.crs.usermanagementservice.dto.BusinessVerificationResponse;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.BusinessVerificationRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.BusinessVerificationService;
import com.crs.usermanagementservice.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Implementation of the {@link BusinessVerificationService} interface.
 * Handles operations related to business verifications with enhanced pagination support.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BusinessVerificationServiceImpl implements BusinessVerificationService {

    private final BusinessVerificationRepository businessVerificationRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            Constants.BUSINESS_VERIFICATION_ID_FIELD, "status", "attempts", "updatedAt", Constants.DEFAULT_SORT_FIELD
    );

    @Override
    public Optional<BusinessVerification> findById(Long businessVerificationId) {
        log.info("Finding business verification by ID: {}", businessVerificationId);
        return businessVerificationRepository.findById(businessVerificationId);
    }

    @Override
    public BusinessVerification findByCompanyId(Long companyId) {
        log.info("Finding business verification by company ID: {}", companyId);
        return businessVerificationRepository.findByCompanyCompanyid(companyId);
    }

    @Override
    public BusinessVerification save(BusinessVerification businessVerification) {
        log.info("Saving business verification for company ID: {}", businessVerification.getCompany().getCompanyid());
        return businessVerificationRepository.save(businessVerification);
    }

    @Override
    public void deleteById(Long businessVerificationId) {
        log.info("Deleting business verification by ID: {}", businessVerificationId);
        businessVerificationRepository.deleteById(businessVerificationId);
    }

    @Override
    public void deleteByCompanyId(Long companyId) {
        log.info("Deleting business verification by company ID: {}", companyId);
        businessVerificationRepository.deleteByCompanyCompanyid(companyId);
    }

    @Override
    public List<BusinessVerification> findAll() {
        log.info("Retrieving all business verifications");
        return businessVerificationRepository.findAll();
    }


    /**
     * Retrieves all business verifications with pagination and validated sorting fields.
     *
     * @param pageable pagination and sorting information
     * @return a page of business verification responses
     */
    @Override
    public Page<BusinessVerificationResponse> getAllBusinessVerifications(Pageable pageable) {
        log.info("Retrieving all business verifications with pagination");
        Page<BusinessVerification> verifications = businessVerificationRepository.findAll(sanitizePageable(pageable));
        return verifications.map(BusinessVerificationResponse::fromBusinessVerification);
    }

    /**
     * Retrieves business verifications by status with pagination and validated sorting fields.
     *
     * @param status   the status to filter by
     * @param pageable pagination and sorting information
     * @return a page of business verification responses
     */
    @Override
    public Page<BusinessVerificationResponse> getBusinessVerificationsByStatus(Status status, Pageable pageable) {
        log.info("Retrieving business verifications with status {} and pagination", status);
        Page<BusinessVerification> verifications = businessVerificationRepository.findByStatus(status, sanitizePageable(pageable));
        return verifications.map(BusinessVerificationResponse::fromBusinessVerification);
    }

    /**
     * Retrieves all business verifications with simple pagination (without sorting).
     *
     * @param page page number
     * @param size page size
     * @return a page of business verification responses
     */
    @Override
    public Page<BusinessVerificationResponse> getAllBusinessVerifications(int page, int size) {
        log.info("Retrieving all business verifications with page {} and size {}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc(Constants.DEFAULT_SORT_FIELD)));
        Page<BusinessVerification> verifications = businessVerificationRepository.findAll(pageable);
        return verifications.map(BusinessVerificationResponse::fromBusinessVerification);
    }

    /**
     * Retrieves business verifications by status with simple pagination (without sorting).
     *
     * @param status status value as a string
     * @param page   page number
     * @param size   page size
     * @return a page of business verification responses
     * @throws ValidationException if status is invalid
     */
    @Override
    public Page<BusinessVerificationResponse> getBusinessVerificationsByStatus(String status, int page, int size) {
        log.info("Retrieving business verifications with status {} and page {} and size {}", status, page, size);
        try {
            Status statusEnum = Status.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc(Constants.DEFAULT_SORT_FIELD)));
            Page<BusinessVerification> verifications = businessVerificationRepository.findByStatus(statusEnum, pageable);
            return verifications.map(BusinessVerificationResponse::fromBusinessVerification);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid status: " + status);
        }
    }

    /**
     * Retrieves business verifications by status with pagination and security user context.
     * This method now properly implements the business logic with PaginationRequest support.
     *
     * @param status       the status to filter by
     * @param page         page number
     * @param size         page size
     * @param securityUser the authenticated user's security context
     * @return a page of business verification responses
     */
    @Override
    public Page<BusinessVerificationResponse> getBusinessVerificationsByStatus(String status, int page, int size, SecurityUser securityUser) {
        log.info("Retrieving business verifications with status {} for user {} with page {} and size {}",
                status, securityUser.email(), page, size);

        boolean isSuperAdmin = securityUser.grantedAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(Constants.ROLE_SUPERADMIN));

        if (!isSuperAdmin) {
            log.warn(Constants.UNAUTHORIZED_BUSINESS_VERIFICATION_ACCESS, securityUser.email());
            throw new ValidationException("Access denied: Only super admins can view business verifications");
        }

        try {
            Status statusEnum = Status.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc(Constants.DEFAULT_SORT_FIELD)));
            Page<BusinessVerification> verifications = businessVerificationRepository.findByStatus(statusEnum, pageable);
            return verifications.map(BusinessVerificationResponse::fromBusinessVerification);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid status: " + status);
        }
    }

    /**
     * Retrieves business verifications by status using PaginationRequest for enhanced sorting support.
     * This method provides the most flexible pagination with proper sort field validation.
     *
     * @param status            the status to filter by
     * @param paginationRequest pagination request with sort information
     * @param securityUser      the authenticated user's security context
     * @return a page of business verification responses
     */
    public Page<BusinessVerificationResponse> getBusinessVerificationsByStatus(String status, PaginationRequest paginationRequest, SecurityUser securityUser) {
        log.info("Retrieving business verifications with status {} using PaginationRequest for user {}", status, securityUser.email());

        boolean isSuperAdmin = securityUser.grantedAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(Constants.ROLE_SUPERADMIN));

        if (!isSuperAdmin) {
            log.warn(Constants.UNAUTHORIZED_BUSINESS_VERIFICATION_ACCESS, securityUser.email());
            throw new ValidationException("Access denied: Only super admins can view business verifications");
        }

        try {
            Status statusEnum = Status.valueOf(status.toUpperCase());
            Pageable pageable = sanitizePageable(paginationRequest.toPageable(Constants.BUSINESS_VERIFICATION_ID_FIELD));
            Page<BusinessVerification> verifications = businessVerificationRepository.findByStatus(statusEnum, pageable);
            return verifications.map(BusinessVerificationResponse::fromBusinessVerification);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid status: " + status);
        }
    }

    /**
     * Retrieves all business verifications using PaginationRequest for enhanced sorting support.
     *
     * @param paginationRequest pagination request with sort information
     * @param securityUser      the authenticated user's security context
     * @return a page of business verification responses
     */
    public Page<BusinessVerificationResponse> getAllBusinessVerifications(PaginationRequest paginationRequest, SecurityUser securityUser) {
        log.info("Retrieving all business verifications using PaginationRequest for user {}", securityUser.email());

        boolean isSuperAdmin = securityUser.grantedAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(Constants.ROLE_SUPERADMIN));

        if (!isSuperAdmin) {
            log.warn(Constants.UNAUTHORIZED_BUSINESS_VERIFICATION_ACCESS, securityUser.email());
            throw new ValidationException("Access denied: Only super admins can view business verifications");
        }

        Pageable pageable = sanitizePageable(paginationRequest.toPageable(Constants.BUSINESS_VERIFICATION_ID_FIELD));
        Page<BusinessVerification> verifications = businessVerificationRepository.findAll(pageable);
        return verifications.map(BusinessVerificationResponse::fromBusinessVerification);
    }

    /**
     * Sanitizes the pageable object to ensure only allowed sorting fields are used.
     * Defaults to sorting by createdAt (descending) if invalid fields are provided.
     * This prevents SQL injection and ensures only valid entity fields are used for sorting.
     *
     * @param pageable original pageable with possibly invalid sort fields
     * @return a sanitized pageable with only valid sort fields
     */
    private Pageable sanitizePageable(Pageable pageable) {
        List<Sort.Order> validOrders = pageable.getSort().stream()
                .filter(order -> ALLOWED_SORT_FIELDS.contains(order.getProperty().toLowerCase()))
                .toList();

        Sort safeSort = validOrders.isEmpty()
                ? Sort.by(Sort.Order.desc(Constants.DEFAULT_SORT_FIELD))
                : Sort.by(validOrders);

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), safeSort);
    }
}