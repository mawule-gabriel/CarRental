package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CreatedOutletResponse;
import com.crs.usermanagementservice.dto.OutletDeactivationDTO;
import com.crs.usermanagementservice.dto.OutletRequestDTO;
import com.crs.usermanagementservice.dto.OutletUpdateDTO;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.Outlet;
import com.crs.usermanagementservice.exception.ResourceNotFoundException;
import com.crs.usermanagementservice.exception.UnauthorizedException;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.UserOutletRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import com.crs.usermanagementservice.util.Constants;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for managing outlets within a company.
 * <p>
 * Provides functionality to create, update, retrieve, and delete outlets,
 * ensuring proper authorization and business verification before any modifications.
 * Handles individual outlet deletion with proper cleanup of user-outlet associations
 * and notification publishing to downstream services.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class OutletManagementService {
    private static final Logger LOG = LoggerFactory.getLogger(OutletManagementService.class);

    private final CompanyService companyService;
    private final OutletService outletService;
    private final BusinessVerificationService businessVerificationService;
    private final UserService userService;
    private final UserOutletRepository userOutletRepository;
    private final SqsProducer sqsProducer;

    /**
     * Retrieves all outlets for the company associated with the given security user.
     *
     * @param paginationRequest the pagination request containing page size and number
     * @param securityUser      the authenticated user's security context
     * @return a paginated list of created outlet responses
     */
    public Page<CreatedOutletResponse> getCompanyOutlets(PaginationRequest paginationRequest, SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException("Company ID not found in user context");
        }
        LOG.info("Retrieving outlets for company ID: {}", companyId);

        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        validateCompanyAndAdmin(companyId, adminId);

        return outletService.findByCompanyId(companyId, paginationRequest.toPageable("outletid"))
                .map(CreatedOutletResponse::fromOutlet);
    }

    /**
     * Creates a new outlet for the company associated with the given security user.
     *
     * @param request      the outlet request DTO containing outlet details
     * @param securityUser the authenticated user's security context
     * @return a response containing details of the created outlet
     */
    @Transactional
    public CreatedOutletResponse createOutlet(OutletRequestDTO request, SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        LOG.info("Creating outlet for company ID: {}", companyId);

        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        Company company = validateCompanyAndAdmin(companyId, adminId);
        verifyCompanyBusinessVerification(companyId);

        Outlet outlet = new Outlet();
        outlet.setCompany(company);
        outlet.setName(request.name());
        outlet.setLocationName(request.locationName());
        outlet.setLatitude(request.latitude());
        outlet.setLongitude(request.longitude());
        outlet.setContactPhone(request.contactPhone());
        outlet.setOutletEmail(request.outletEmail());
        outlet.setManagerName(request.managerName());

        Outlet savedOutlet = outletService.save(outlet);
        LOG.info("Successfully created outlet ID: {} for company ID: {}", savedOutlet.getOutletid(), companyId);

        return new CreatedOutletResponse(
                savedOutlet.getOutletid(),
                savedOutlet.getName(),
                savedOutlet.getBranchCode(),
                savedOutlet.getLocationName(),
                savedOutlet.getLatitude(),
                savedOutlet.getLongitude(),
                savedOutlet.getContactPhone(),
                savedOutlet.getOutletEmail(),
                savedOutlet.getManagerName(),
                savedOutlet.getStatus()
        );
    }

    /**
     * Updates an existing outlet for the company associated with the given security user.
     *
     * @param outletId     the ID of the outlet to update
     * @param updateDTO    the DTO containing updated outlet details
     * @param securityUser the authenticated user's security context
     * @return a response containing details of the updated outlet
     */
    @Transactional
    public CreatedOutletResponse updateOutlet(Long outletId, OutletUpdateDTO updateDTO, SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException("Company ID not found in user context");
        }
        LOG.info("Updating outlet ID: {} for company ID: {}", outletId, companyId);

        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        validateCompanyAndAdmin(companyId, adminId);
        verifyCompanyBusinessVerification(companyId);

        if (!outletService.existsByCompanyIdAndOutletId(companyId, outletId)) {
            throw new ResourceNotFoundException(Constants.OUTLET_NOT_FOUND_OR_NOT_BELONG);
        }

        return outletService.updateOutlet(outletId, updateDTO);
    }

    /**
     * Deletes an outlet for the company associated with the given security user.
     * Performs comprehensive cleanup including user-outlet associations and publishes
     * deactivation notifications to downstream services.
     *
     * @param outletId     the ID of the outlet to delete
     * @param securityUser the authenticated user's security context
     * @return true if the outlet was successfully deleted, false otherwise
     */
    @Transactional
    public boolean deleteOutlet(Long outletId, SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException("Company ID not found in user context");
        }
        LOG.info("Deleting outlet ID: {} for company ID: {}", outletId, companyId);

        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        validateCompanyAndAdmin(companyId, adminId);

        if (!outletService.existsByCompanyIdAndOutletId(companyId, outletId)) {
            throw new ResourceNotFoundException(Constants.OUTLET_NOT_FOUND_OR_NOT_BELONG);
        }
        return performOutletDeletion(outletId);
    }

    /**
     * Performs the actual outlet deletion process including cleanup of user-outlet associations
     * and publishing deactivation notifications to downstream services.
     *
     * @param outletId the ID of the outlet to delete
     * @return true if the deletion was successful, false otherwise
     */
    private boolean performOutletDeletion(Long outletId) {
        try {
            LOG.info("Performing deletion for outlet ID: {}", outletId);

            deleteUserOutletAssociations(outletId);

            outletService.deleteById(outletId);

            publishOutletDeactivationNotification(List.of(outletId));

            LOG.info("Successfully deleted outlet ID: {}", outletId);
            return true;
        } catch (Exception e) {
            LOG.error("Failed to delete outlet ID: {} - {}", outletId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Deletes user-outlet associations for the specified outlet.
     *
     * @param outletId the ID of the outlet whose associations should be deleted
     */
    private void deleteUserOutletAssociations(Long outletId) {
        LOG.info("Deleting user-outlet associations for outlet ID: {}", outletId);
        userOutletRepository.deleteByIdOutletidIn(List.of(outletId));
    }

    /**
     * Publishes outlet deactivation notification to the Vehicle Service.
     *
     * @param outletIds the list of outlet IDs to deactivate
     */
    private void publishOutletDeactivationNotification(List<Long> outletIds) {
        try {
            OutletDeactivationDTO notification = new OutletDeactivationDTO(outletIds, "OUTLET_DELETION");
            sqsProducer.produce(Constants.OUTLET_DEACTIVATION_QUEUE, notification);
            LOG.info("Published outlet deactivation notification for outlet(s): {}", outletIds);
        } catch (Exception e) {
            LOG.error("Failed to publish outlet deactivation notification for outlet(s): {} - {}",
                    outletIds, e.getMessage(), e);
        }
    }

    /**
     * Validates that the requesting user is authorized to access the specified company
     * and that they are the admin of that company.
     *
     * @param companyId the ID of the company to validate
     * @param adminId   the ID of the admin user
     * @return the validated Company entity
     * @throws ResourceNotFoundException if the company does not exist
     * @throws UnauthorizedException     if the admin is not authorized for the company
     */
    private Company validateCompanyAndAdmin(Long companyId, Long adminId) {
        Company company = companyService.findById(companyId)
                .orElseThrow(() -> {
                    LOG.error("Company not found for ID: {}", companyId);
                    return new ResourceNotFoundException(Constants.COMPANY_NOT_FOUND + companyId);
                });

        if (!company.getAdminid().equals(adminId)) {
            LOG.warn("Unauthorized access attempt by admin ID: {} for company ID: {}", adminId, companyId);
            throw new UnauthorizedException(Constants.ADMIN_UNAUTHORIZED);
        }
        return company;
    }

    /**
     * Verifies that the company has a valid business verification record.
     *
     * @param companyId the ID of the company to verify
     * @throws ValidationException if the business verification is not found or not approved
     */
    private void verifyCompanyBusinessVerification(Long companyId) {
        var verification = businessVerificationService.findByCompanyId(companyId);
        if (verification == null) {
            throw new ValidationException(Constants.BUSINESS_VERIFICATION_NOT_FOUND);
        }
        if (verification.getStatus() != com.crs.usermanagementservice.enums.Status.APPROVED) {
            throw new ValidationException(Constants.COMPANY_NOT_VERIFIED);
        }
    }
}