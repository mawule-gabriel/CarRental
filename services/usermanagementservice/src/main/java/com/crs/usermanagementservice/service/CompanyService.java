package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CompanyPublicDetailsDTO;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.security.SecurityUser;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service interface for managing {@link Company} entities.
 * <p>
 * Provides methods to retrieve, save, and delete companies, including
 * pagination and filtering by verification status. All pagination methods
 * use entity-specific default sorting (companyid) for consistent results.
 * </p>
 */
public interface CompanyService {
    /**
     * Finds a company by its unique identifier.
     *
     * @param companyId the ID of the company to find
     * @return an {@link Optional} containing the company if found, or empty otherwise
     */
    Optional<Company> findById(Long companyId);

    /**
     * Finds a company by the ID of its admin user.
     *
     * @param adminId the ID of the admin user
     * @return the company associated with the given admin ID
     */
    Company findByAdminId(Long adminId);

    /**
     * Retrieves all companies.
     *
     * @return a list of all companies
     */
    List<Company> findAll();

    /**
     * Saves a company entity.
     *
     * @param company the company to save
     * @return the saved company
     */
    Company save(Company company);

    /**
     * Deletes a company by its unique identifier.
     * Performs cascading deletion of related entities and sends notification email.
     *
     * @param companyId the ID of the company to delete
     * @return true if the deletion was successful, false otherwise
     */
    boolean deleteCompany(Long companyId);

    /**
     * Deletes a company by its unique identifier, ensuring the request is made by an admin.
     * Performs cascading deletion of related entities and sends notification email.
     *
     * @param companyId  the ID of the company to delete
     * @param adminEmail the email of the admin requesting the deletion
     * @return true if the deletion was successful, false otherwise
     */
    @Transactional
    boolean deleteCompany(Long companyId, String adminEmail);

    // Basic pagination methods (with Pageable - for internal use with validated sort fields)

    /**
     * Retrieves all companies with pagination support and validated sort fields.
     * Uses companyid as default sort field for Company entities.
     *
     * @param pageable the pagination information with entity-appropriate sorting
     * @return a paginated list of companies
     */
    Page<Company> findAll(Pageable pageable);

    /**
     * Finds companies by their verification status with pagination support and validated sort fields.
     * Uses companyid as default sort field for Company entities.
     *
     * @param status   the verification status to filter by
     * @param pageable the pagination information with entity-appropriate sorting
     * @return a paginated list of companies with the specified verification status
     */
    Page<Company> findByVerificationStatus(Status status, Pageable pageable);

    // Enhanced pagination methods with PaginationRequest (recommended approach)

    /**
     * Retrieves all companies using PaginationRequest for enhanced sorting support.
     * Provides flexible pagination with proper sort field validation.
     *
     * @param paginationRequest pagination request with sort information
     * @return a paginated list of companies
     */
    Page<Company> findAll(PaginationRequest paginationRequest);

    /**
     * Finds companies by their verification status using PaginationRequest for enhanced sorting support.
     * Provides flexible pagination with proper sort field validation.
     *
     * @param status            the verification status to filter by
     * @param paginationRequest pagination request with sort information
     * @return a paginated list of companies with the specified verification status
     */
    Page<Company> findByVerificationStatus(Status status, PaginationRequest paginationRequest);

    /**
     * Retrieves all companies with enhanced pagination and security validation.
     * Provides comprehensive company management for admin users.
     *
     * @param paginationRequest pagination request with sort information
     * @param securityUser      the authenticated user (must be SUPERADMIN)
     * @return a paginated list of companies
     */
    Page<Company> findAll(PaginationRequest paginationRequest, SecurityUser securityUser);

    /**
     * Finds companies by their verification status with enhanced pagination and security validation.
     * Provides comprehensive company management for admin users.
     *
     * @param status            the verification status to filter by
     * @param paginationRequest pagination request with sort information
     * @param securityUser      the authenticated user (must be SUPERADMIN)
     * @return a paginated list of companies with the specified verification status
     */
    Page<Company> findByVerificationStatus(Status status, PaginationRequest paginationRequest, SecurityUser securityUser);

    /**
     * Retrieves companies associated with specific outlet IDs.
     * Uses PaginationRequest for enhanced sorting and filtering capabilities.
     * @param outletIds list of outlet IDs to filter companies by
     * @param pageable pagination request
     * @return a paginated list of companies associated with the specified outlet IDs
     * @author Edem
     */
    Page<CompanyPublicDetailsDTO> getCompaniesByCarSearch(Set<Long> outletIds, Pageable pageable);
}