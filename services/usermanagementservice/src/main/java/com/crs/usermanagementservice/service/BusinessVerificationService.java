package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.BusinessVerificationResponse;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.security.SecurityUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing {@link BusinessVerification} entities.
 * Provides methods for CRUD operations and pagination with proper security controls.
 */
public interface BusinessVerificationService {

    // Basic CRUD operations
    Optional<BusinessVerification> findById(Long businessVerificationId);

    BusinessVerification findByCompanyId(Long companyId);

    BusinessVerification save(BusinessVerification businessVerification);

    void deleteById(Long businessVerificationId);

    void deleteByCompanyId(Long companyId);

    List<BusinessVerification> findAll();

    /**
     * Finds all business verifications with pagination
     *
     * @param pageable Pagination information with validated sort fields
     * @return Page of business verification responses
     */
    Page<BusinessVerificationResponse> getAllBusinessVerifications(Pageable pageable);

    /**
     * Finds business verifications by status with pagination
     *
     * @param status   Status to filter by
     * @param pageable Pagination information with validated sort fields
     * @return Page of business verification responses
     */
    Page<BusinessVerificationResponse> getBusinessVerificationsByStatus(Status status, Pageable pageable);

    // Simple pagination methods (backward compatibility)

    /**
     * Finds all business verifications with pagination
     *
     * @param page Page number
     * @param size Page size
     * @return Page of business verification responses
     */
    Page<BusinessVerificationResponse> getAllBusinessVerifications(int page, int size);

    /**
     * Finds business verifications by status with pagination
     *
     * @param status Status to filter by
     * @param page   Page number
     * @param size   Page size
     * @return Page of business verification responses
     */
    Page<BusinessVerificationResponse> getBusinessVerificationsByStatus(String status, int page, int size);

    /**
     * Finds business verifications by status with pagination and security user context
     *
     * @param status       Status to filter by
     * @param page         Page number
     * @param size         Page size
     * @param securityUser The authenticated user (must be SUPERADMIN)
     * @return Page of business verification responses
     */
    Page<BusinessVerificationResponse> getBusinessVerificationsByStatus(String status, int page, int size, SecurityUser securityUser);


    /**
     * Finds business verifications by status using PaginationRequest for enhanced sorting support.
     * This method provides the most flexible pagination with proper sort field validation.
     *
     * @param status            Status to filter by
     * @param paginationRequest Pagination request with sort information
     * @param securityUser      The authenticated user (must be SUPERADMIN)
     * @return Page of business verification responses
     */
    Page<BusinessVerificationResponse> getBusinessVerificationsByStatus(String status, PaginationRequest paginationRequest, SecurityUser securityUser);

    /**
     * Finds all business verifications using PaginationRequest for enhanced sorting support.
     *
     * @param paginationRequest Pagination request with sort information
     * @param securityUser      The authenticated user (must be SUPERADMIN)
     * @return Page of business verification responses
     */
    Page<BusinessVerificationResponse> getAllBusinessVerifications(PaginationRequest paginationRequest, SecurityUser securityUser);
}