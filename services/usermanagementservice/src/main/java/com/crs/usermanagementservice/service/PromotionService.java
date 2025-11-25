package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CompanyPromotionDto;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.dto.PromotionRequestDTO;
import com.crs.usermanagementservice.dto.PromotionResponseDTO;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.Outlet;
import com.crs.usermanagementservice.entity.Promotion;
import com.crs.usermanagementservice.enums.PromotionStatus;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.PromotionRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing promotions within a company.
 * <p>
 * Provides functionality to create, retrieve, update, and manage promotions,
 * ensuring proper validation and authorization checks.
 * </p>
 */
@Service
public class PromotionService {
    private static final Logger LOG = LoggerFactory.getLogger(PromotionService.class);

    private final PromotionRepository promotionRepository;
    private final CompanyService companyService;
    private final UserService userService;
    private final OutletService outletService;
    private PromotionService self;

    public PromotionService(PromotionRepository promotionRepository,
                            CompanyService companyService,
                            UserService userService,
                            OutletService outletService) {
        this.promotionRepository = promotionRepository;
        this.companyService = companyService;
        this.userService = userService;
        this.outletService = outletService;
    }

    @Autowired
    @Lazy
    public void setSelf(PromotionService self) {
        this.self = self;
    }

    /**
     * Creates a new promotion for the company associated with the given security user.
     * Validates the promotion dates and ensures the user has access to the company.
     *
     * @param request      the promotion request containing details
     * @param securityUser the security user making the request
     * @return the created promotion response DTO
     */
    @Transactional
    public PromotionResponseDTO createPromotion(PromotionRequestDTO request, SecurityUser securityUser) {
        LOG.info("Creating promotion for company: {}", securityUser.companyId());

        validatePromotionDates(request.startDate(), request.endDate());
        Company company = validateCompanyAccess(securityUser);

        Promotion promotion = buildPromotionFromRequest(request, company);
        Promotion savedPromotion = promotionRepository.save(promotion);

        LOG.info("Successfully created promotion ID: {} for company: {}",
                savedPromotion.getPromotionId(), company.getCompanyid());

        return PromotionResponseDTO.fromPromotion(savedPromotion);
    }

    /**
     * Builds a Promotion entity from the provided request DTO.
     *
     * @param request the promotion request DTO
     * @param company the company associated with the promotion
     * @return a new Promotion entity
     */
    private Promotion buildPromotionFromRequest(PromotionRequestDTO request, Company company) {
        Promotion promotion = new Promotion();
        promotion.setCompany(company);
        promotion.setTitle(request.title());
        promotion.setDescription(request.description());
        promotion.setDiscountType(request.discountType());
        promotion.setDiscountValue(request.discountValue());
        promotion.setMinimumBookingAmount(request.minimumBookingAmount());
        promotion.setMaximumDiscountAmount(request.maximumDiscountAmount());
        promotion.setStartDate(request.startDate());
        promotion.setEndDate(request.endDate());
        return promotion;
    }

    /**
     * Retrieves promotions for the company associated with the given security user.
     * Automatically updates expired promotions before fetching the list.
     *
     * @param paginationRequest the pagination request containing page size and number
     * @param securityUser      the security user whose company promotions are to be retrieved
     * @return a paginated list of promotion response DTOs
     */
    public Page<PromotionResponseDTO> getCompanyPromotions(PaginationRequest paginationRequest, SecurityUser securityUser) {
        Company company = validateCompanyAccess(securityUser);
        LOG.info("Retrieving promotions for company ID: {}", company.getCompanyid());

        self.updateExpiredPromotions(company.getCompanyid());

        return getPromotionsForCompany(company.getCompanyid(), paginationRequest);
    }

    /**
     * Retrieves promotions for a specific company by its ID.
     *
     * @param companyId         the ID of the company
     * @param paginationRequest the pagination request containing page size and number
     * @return a paginated list of promotion response DTOs
     */
    private Page<PromotionResponseDTO> getPromotionsForCompany(Long companyId, PaginationRequest paginationRequest) {
        return promotionRepository.findByCompanyCompanyidOrderByCreatedAtDesc(
                companyId,
                paginationRequest.toPageable("createdAt")
        ).map(PromotionResponseDTO::fromPromotion);
    }

    /**
     * Retrieves active promotions for a specific company.
     * Automatically updates expired promotions before fetching the list.
     *
     * @param companyId the ID of the company
     * @return a list of active promotion response DTOs
     */
    public List<PromotionResponseDTO> getActivePromotionsByCompanyId(Long companyId) {
        LOG.info("Fetching active promotions for company ID: {}", companyId);

        self.updateExpiredPromotions(companyId);

        return getActivePromotions(companyId);
    }

    /**
     * Retrieves active promotions for a specific company.
     *
     * @param companyId the ID of the company
     * @return a list of active promotion response DTOs
     */
    private List<PromotionResponseDTO> getActivePromotions(Long companyId) {
        LocalDateTime currentDate = LocalDateTime.now(ZoneOffset.UTC);

        LOG.info("Searching for active promotions with companyId: {}, status: {}, currentDate: {}",
                companyId, PromotionStatus.ACTIVE, currentDate);

        List<Promotion> activePromotions = promotionRepository.findActivePromotionsByCompanyId(
                companyId,
                PromotionStatus.ACTIVE,
                currentDate
        );

        LOG.info("Found {} active promotions for company {}", activePromotions.size(), companyId);

        return activePromotions.stream()
                .map(PromotionResponseDTO::fromPromotion)
                .toList();
    }

    /**
     * Updates the status of a promotion by its ID.
     * Validates that the user has access to the promotion and updates its status accordingly.
     *
     * @param promotionId  the ID of the promotion to update
     * @param status       the new status to set for the promotion
     * @param securityUser the security user making the request
     * @return the updated promotion response DTO
     */
    @Transactional
    public PromotionResponseDTO updatePromotionStatus(Long promotionId, PromotionStatus status, SecurityUser securityUser) {
        Company company = validateCompanyAccess(securityUser);

        Promotion promotion = promotionRepository.findById(promotionId)
                .orElseThrow(() -> new ValidationException("Promotion not found"));

        if (!promotion.getCompany().getCompanyid().equals(company.getCompanyid())) {
            throw new ValidationException("Unauthorized access to promotion");
        }

        promotion.setStatus(status);
        Promotion updatedPromotion = promotionRepository.save(promotion);

        LOG.info("Updated promotion ID: {} status to: {}", promotionId, status);
        return PromotionResponseDTO.fromPromotion(updatedPromotion);
    }

    /**
     * Updates the status of expired promotions for a specific company.
     * Marks promotions as EXPIRED if their end date is before the current date.
     *
     * @param companyId the ID of the company whose promotions are to be updated
     */
    @Transactional
    public void updateExpiredPromotions(Long companyId) {
        LocalDateTime currentDate = LocalDateTime.now(ZoneOffset.UTC);

        List<Promotion> expiredPromotions = promotionRepository.findExpiredPromotionsByCompanyId(
                companyId, currentDate);

        expiredPromotions.forEach(promotion -> promotion.setStatus(PromotionStatus.EXPIRED));
        promotionRepository.saveAll(expiredPromotions);

        if (!expiredPromotions.isEmpty()) {
            LOG.info("Updated {} expired promotions for company ID: {}", expiredPromotions.size(), companyId);
        }
    }

    /**
     * Retrieves currently running promotions for a specific company.
     * These are promotions that have started and are still ongoing (not expired).
     * Automatically updates expired promotions before fetching the list.
     *
     * @param companyId the ID of the company
     * @return a list of currently running promotion response DTOs
     */
    public List<PromotionResponseDTO> getCurrentlyRunningPromotionsByCompanyId(Long companyId) {
        LOG.info("Fetching currently running promotions for company ID: {}", companyId);

        self.updateExpiredPromotions(companyId);

        return getCurrentlyRunningPromotions(companyId);
    }

    /**
     * Validates that the company exists and that the user is the admin of that company.
     * Throws an exception if the company is not found or if the user is not authorized.
     *
     * @param companyId the ID of the company to validate
     * @param adminId   the ID of the admin user
     * @return the validated Company entity
     */
    private Company validateCompanyAndAdmin(Long companyId, Long adminId) {
        Company company = companyService.findById(companyId)
                .orElseThrow(() -> {
                    LOG.error("Company not found for ID: {}", companyId);
                    return new ValidationException("Company not found");
                });

        if (!company.getAdminid().equals(adminId)) {
            LOG.warn("Unauthorized access attempt by admin ID: {} for company ID: {}", adminId, companyId);
            throw new ValidationException("Unauthorized access: Only company admin can manage promotions");
        }
        return company;
    }

    /**
     * Validates that the security user has access to the company associated with their context.
     * Throws an exception if the company ID is not found or if the user is not authorized.
     *
     * @param securityUser the security user whose company access is to be validated
     * @return the validated Company entity
     */
    private Company validateCompanyAccess(SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException("Company ID not found in user context");
        }

        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        return validateCompanyAndAdmin(companyId, adminId);
    }

    /**
     * Validates the start and end dates of a promotion.
     * Ensures that the end date is after the start date and that the start date is not in the past.
     *
     * @param startDate the start date of the promotion
     * @param endDate   the end date of the promotion
     * @throws ValidationException if validation fails
     */
    private void validatePromotionDates(LocalDateTime startDate, LocalDateTime endDate) {
        if (endDate.isBefore(startDate)) {
            throw new ValidationException("End date must be after start date");
        }
        if (startDate.isBefore(LocalDateTime.now().minusHours(1))) {
            throw new ValidationException("Start date cannot be in the past");
        }
    }

    /**
     * Retrieves currently running promotions for a specific company.
     *
     * @param companyId the ID of the company
     * @return a list of currently running promotion response DTOs
     */
    private List<PromotionResponseDTO> getCurrentlyRunningPromotions(Long companyId) {
        LocalDateTime currentDate = LocalDateTime.now(ZoneOffset.UTC);

        LOG.info("Searching for currently running promotions with companyId: {}, status: {}, currentDate: {}",
                companyId, PromotionStatus.ACTIVE, currentDate);

        List<Promotion> runningPromotions = promotionRepository.findCurrentlyRunningPromotionsByCompanyId(
                companyId,
                PromotionStatus.ACTIVE,
                currentDate
        );

        LOG.info("Found {} currently running promotions for company {}", runningPromotions.size(), companyId);

        return runningPromotions.stream()
                .map(PromotionResponseDTO::fromPromotion)
                .toList();
    }

    /**
     * Deletes a promotion by its ID.
     * Validates that the user has access to the promotion before deletion.
     * Only allows deletion of promotions that belong to the user's company.
     *
     * @param promotionId  the ID of the promotion to delete
     * @param securityUser the security user making the request
     * @throws ValidationException if promotion not found or unauthorized access
     */
    @Transactional
    public void deletePromotion(Long promotionId, SecurityUser securityUser) {
        LOG.info("Attempting to delete promotion ID: {} by user: {}", promotionId, securityUser.email());

        Company company = validateCompanyAccess(securityUser);

        Promotion promotion = promotionRepository.findById(promotionId)
                .orElseThrow(() -> {
                    LOG.error("Promotion not found for ID: {}", promotionId);
                    return new ValidationException("Promotion not found");
                });
        if (!promotion.getCompany().getCompanyid().equals(company.getCompanyid())) {
            LOG.warn("Unauthorized deletion attempt by user: {} for promotion ID: {} belonging to company: {}",
                    securityUser.email(), promotionId, promotion.getCompany().getCompanyid());
            throw new ValidationException("Unauthorized access: Cannot delete promotion from another company");
        }

        validatePromotionDeletion(promotion);

        promotionRepository.deleteById(promotionId);

        LOG.info("Successfully deleted promotion ID: {} for company: {} by user: {}",
                promotionId, company.getCompanyid(), securityUser.email());
    }

    /**
     * Validates whether a promotion can be deleted based on business rules.
     * Override this method to add custom validation logic.
     *
     * @param promotion the promotion to validate for deletion
     * @throws ValidationException if the promotion cannot be deleted
     */
    private void validatePromotionDeletion(Promotion promotion) {

        LocalDateTime currentDate = LocalDateTime.now(ZoneOffset.UTC);
        if (promotion.getStatus() == PromotionStatus.ACTIVE &&
                promotion.getStartDate().isBefore(currentDate) &&
                promotion.getEndDate().isAfter(currentDate)) {
            throw new ValidationException("Cannot delete a currently running promotion");
        }

    }

    /**
     * Retrieves currently running promotions for a company by outlet ID.
     * Validates that the outlet exists and belongs to a company.
     *
     * @param outletId the ID of the outlet
     * @return a list of currently running promotion response DTOs
     */
    public List<PromotionResponseDTO> getCurrentlyRunningPromotionsByOutletId(Long outletId) {
        LOG.info("Fetching currently running promotions for outlet ID: {}", outletId);
        Outlet outlet = outletService.findById(outletId)
                .orElseThrow(() -> new ValidationException("Outlet not found with ID: " + outletId));

        Long companyId = outlet.getCompany().getCompanyid();
        LOG.info("Found outlet {} belongs to company {}", outletId, companyId);

        self.updateExpiredPromotions(companyId);
        return getCurrentlyRunningPromotions(companyId);
    }


    public Optional<CompanyPromotionDto> getRunningPromotionInfo(Long outletId, BigDecimal bookingCost) {
        return promotionRepository.findTopPromotionDetailsByOutletAndCost(outletId, bookingCost);
    }



}
