package com.crs.usermanagementservice.service.impl;

import com.crs.usermanagementservice.dto.*;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.Outlet;
import com.crs.usermanagementservice.entity.Promotion;
import com.crs.usermanagementservice.enums.PromotionStatus;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.exception.WebClientCallException;
import com.crs.usermanagementservice.repository.*;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.CompanyService;
import com.crs.usermanagementservice.service.EmailService;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import com.crs.usermanagementservice.util.Constants;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.crs.usermanagementservice.util.Constants.FAILED_TO_FETCH_AVERAGE_RATING;

/**
 * Service implementation for managing {@link Company} entities.
 * <p>
 * Provides methods to retrieve, save, and delete companies, including
 * cascading deletions of related outlets, business verifications, and user associations.
 * Sends notification emails upon successful company deletion.
 * Enhanced with entity-specific pagination and sort field validation.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final BusinessVerificationRepository businessVerificationRepository;
    private final OutletRepository outletRepository;
    private final UserOutletRepository userOutletRepository;
    private final EmailService emailService;
    private final PromotionRepository promotionRepository;
    private final SqsProducer sqsProducer;
    private static final Logger LOG = LoggerFactory.getLogger(CompanyServiceImpl.class);

    private final WebClient webClient;

    private static final String DEFAULT_SORT_FIELD = "companyid";

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            DEFAULT_SORT_FIELD, "name", "email", "phone", "address", "createdAt", "updatedAt"
    );

    private static final String PUBLIC_DEFAULT_SORT_FIELD = "name";

    /**
     * Retrieves a company by its unique identifier.
     *
     * @param companyId the ID of the company to find
     * @return an {@link Optional} containing the company if found, or empty otherwise
     */
    @Override
    public Optional<Company> findById(Long companyId) {
        return companyRepository.findById(companyId);
    }

    /**
     * Finds a company by the ID of its admin user.
     *
     * @param adminId the ID of the admin user
     * @return the company associated with the given admin ID
     */
    @Override
    public Company findByAdminId(Long adminId) {
        return companyRepository.findByAdminid(adminId);
    }

    /**
     * Retrieves all companies.
     *
     * @return a list of all companies
     */
    @Override
    public List<Company> findAll() {
        return companyRepository.findAll();
    }

    /**
     * Retrieves all companies with pagination support and validated sort fields.
     *
     * @param pageable the pagination information
     * @return a paginated list of companies
     */
    @Override
    public Page<Company> findAll(Pageable pageable) {
        return companyRepository.findAll(sanitizePageable(pageable));
    }

    /**
     * Finds companies by their verification status with pagination support and validated sort fields.
     *
     * @param status   the verification status to filter by
     * @param pageable the pagination information
     * @return a paginated list of companies with the specified verification status
     */
    @Override
    public Page<Company> findByVerificationStatus(Status status, Pageable pageable) {
        return companyRepository.findByVerificationStatus(status, sanitizePageable(pageable));
    }

    /**
     * Retrieves all companies using PaginationRequest for enhanced sorting support.
     *
     * @param paginationRequest pagination request with sort information
     * @return a paginated list of companies
     */
    @Override
    public Page<Company> findAll(PaginationRequest paginationRequest) {
        LOG.info("Retrieving all companies using PaginationRequest");
        Pageable pageable = sanitizePageable(paginationRequest.toPageable(DEFAULT_SORT_FIELD));
        return companyRepository.findAll(pageable);
    }

    /**
     * Finds companies by their verification status using PaginationRequest for enhanced sorting support.
     *
     * @param status            the verification status to filter by
     * @param paginationRequest pagination request with sort information
     * @return a paginated list of companies with the specified verification status
     */
    @Override
    public Page<Company> findByVerificationStatus(Status status, PaginationRequest paginationRequest) {
        LOG.info("Retrieving companies with status {} using PaginationRequest", status);
        Pageable pageable = sanitizePageable(paginationRequest.toPageable(DEFAULT_SORT_FIELD));
        return companyRepository.findByVerificationStatus(status, pageable);
    }

    /**
     * Retrieves all companies with enhanced pagination and security validation.
     *
     * @param paginationRequest pagination request with sort information
     * @param securityUser      the authenticated user (must be SUPERADMIN)
     * @return a paginated list of companies
     */
    @Override
    public Page<Company> findAll(PaginationRequest paginationRequest, SecurityUser securityUser) {
        LOG.info("Retrieving all companies with security validation for user {}", securityUser.email());

        boolean isSuperAdmin = securityUser.grantedAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_SUPERADMIN"));

        if (!isSuperAdmin) {
            LOG.warn("Unauthorized access attempt to companies by user: {}", securityUser.email());
            throw new ValidationException("Access denied: Only super admins can view all companies");
        }

        Pageable pageable = sanitizePageable(paginationRequest.toPageable(DEFAULT_SORT_FIELD));
        return companyRepository.findAll(pageable);
    }

    /**
     * Finds companies by their verification status with enhanced pagination and security validation.
     *
     * @param status            the verification status to filter by
     * @param paginationRequest pagination request with sort information
     * @param securityUser      the authenticated user (must be SUPERADMIN)
     * @return a paginated list of companies with the specified verification status
     */
    @Override
    public Page<Company> findByVerificationStatus(Status status, PaginationRequest paginationRequest, SecurityUser securityUser) {
        LOG.info("Retrieving companies with status {} and security validation for user {}", status, securityUser.email());

        boolean isSuperAdmin = securityUser.grantedAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_SUPERADMIN"));

        if (!isSuperAdmin) {
            LOG.warn("Unauthorized access attempt to companies by status by user: {}", securityUser.email());
            throw new ValidationException("Access denied: Only super admins can view companies by status");
        }

        Pageable pageable = sanitizePageable(paginationRequest.toPageable(DEFAULT_SORT_FIELD));
        return companyRepository.findByVerificationStatus(status, pageable);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<CompanyPublicDetailsDTO> getCompaniesByCarSearch(Set<Long> outletIds, Pageable pageable) {
        return companyRepository.findCompaniesByOutletIds(outletIds, pageable)
                .map(this::buildCompanyPublicDetailsDTO);
    }

    /**
     * Saves a company entity.
     *
     * @param company the company to save
     * @return the saved company
     */
    @Override
    public Company save(Company company) {
        return companyRepository.save(company);
    }

    /**
     * Deletes a company and all associated outlets, user-outlet associations, and business verifications.
     * Automatically retrieves the admin email from the company record and sends a notification email upon successful deletion.
     * Performs bulk deletion of all company outlets and publishes appropriate notifications.
     *
     * @param companyId the ID of the company to delete
     * @return true if the deletion was successful, false otherwise
     */
    @Transactional
    @Override
    public boolean deleteCompany(Long companyId) {
        try {
            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new ValidationException(Constants.COMPANY_NOT_FOUND));

            String adminEmail = company.getAdminEmail();
            if (adminEmail == null) {
                LOG.error("Admin email not found for company: {}", companyId);
                return false;
            }

            return performCompanyDeletion(companyId, adminEmail, company);
        } catch (Exception e) {
            LOG.error("Failed to delete company: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Deletes a company and all associated outlets, user-outlet associations, and business verifications.
     * Sends a notification email to the specified admin email upon successful deletion.
     * Performs bulk deletion of all company outlets and publishes appropriate notifications.
     *
     * @param companyId  the ID of the company to delete
     * @param adminEmail the email address of the admin to notify
     * @return true if the deletion was successful, false otherwise
     */
    @Transactional
    @Override
    public boolean deleteCompany(Long companyId, String adminEmail) {
        try {
            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new ValidationException(Constants.COMPANY_NOT_FOUND));

            return performCompanyDeletion(companyId, adminEmail, company);
        } catch (Exception e) {
            LOG.error("Failed to delete company: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Performs the actual company deletion process including cascading deletions
     * of related entities and sending notification email. Handles bulk outlet deletion
     * and publishes notifications to downstream services.
     *
     * @param companyId  the ID of the company to delete
     * @param adminEmail the email address of the admin to notify
     * @param company    the company entity to delete
     * @return true if the deletion was successful, false otherwise
     */
    private boolean performCompanyDeletion(Long companyId, String adminEmail, Company company) {
        LOG.info("Deleting company with ID: {} for admin: {}", companyId, adminEmail);

        List<Outlet> outlets = outletRepository.findByCompanyCompanyid(companyId);
        List<Long> outletIds = outlets.stream()
                .map(Outlet::getOutletid)
                .toList();

        deleteBulkUserOutletAssociations(companyId);
        outletRepository.deleteByCompanyCompanyid(companyId);
        businessVerificationRepository.deleteByCompanyCompanyid(companyId);
        companyRepository.deleteById(companyId);

        sendCompanyDeletionEmail(adminEmail, company.getName());
        publishCompanyDeletionNotification(company.getAdminid(), companyId);

        if (!outletIds.isEmpty()) {
            publishBulkOutletDeactivationNotification(outletIds);
        }

        LOG.info("Successfully deleted company: {}", companyId);
        return true;
    }

    /**
     * Deletes user-outlet associations for all outlets belonging to the specified company.
     * This is used during bulk company deletion to clean up all outlet associations at once.
     *
     * @param companyId the ID of the company whose outlet associations should be deleted
     */
    private void deleteBulkUserOutletAssociations(Long companyId) {
        List<Outlet> outlets = outletRepository.findByCompanyCompanyid(companyId);
        List<Long> outletIds = outlets.stream()
                .map(Outlet::getOutletid)
                .toList();

        if (!outletIds.isEmpty()) {
            LOG.info("Deleting user-outlet associations for company: {} (bulk deletion)", companyId);
            userOutletRepository.deleteByIdOutletidIn(outletIds);
        }
    }

    /**
     * Sends a notification email to the admin when a company is deleted.
     *
     * @param adminEmail  the email address of the admin
     * @param companyName the name of the company that was deleted
     */
    private void sendCompanyDeletionEmail(String adminEmail, String companyName) {
        try {
            emailService.sendHtmlEmail(
                    adminEmail,
                    "Company Account Deleted",
                    "company-deletion-template",
                    "companyName",
                    companyName
            );
            LOG.info("Sent company deletion notification email to: {}", adminEmail);
        } catch (Exception e) {
            LOG.error("Failed to send company deletion email: {}", e.getMessage(), e);
        }
    }

    /**
     * Publishes a notification to the Auth Service when a company is deleted.
     *
     * @param adminId   the ID of the admin whose company is deleted
     * @param companyId the ID of the deleted company
     */
    private void publishCompanyDeletionNotification(Long adminId, Long companyId) {
        try {
            CompanyDeletionNotificationDTO notification = new CompanyDeletionNotificationDTO(adminId, companyId);
            sqsProducer.produce(Constants.COMPANY_DELETION_QUEUE, notification);
            LOG.info("Published company deletion notification for admin {} and company {} to Auth Service", adminId, companyId);
        } catch (Exception e) {
            LOG.error("Failed to publish company deletion notification to Auth Service: {}", e.getMessage(), e);
        }
    }

    /**
     * Publishes bulk outlet deactivation notification to the Vehicle Service for company deletion.
     * This handles notification for all outlets being deactivated due to company deletion.
     *
     * @param outletIds the list of outlet IDs to deactivate
     */
    private void publishBulkOutletDeactivationNotification(List<Long> outletIds) {
        try {
            OutletDeactivationDTO notification = new OutletDeactivationDTO(outletIds, "COMPANY_DELETION");
            sqsProducer.produce(Constants.OUTLET_DEACTIVATION_QUEUE, notification);
            LOG.info("Published bulk outlet deactivation notification for {} outlets to Vehicle Service: {}",
                    outletIds.size(), outletIds);
        } catch (Exception e) {
            LOG.error("Failed to publish bulk outlet deactivation notification to Vehicle Service: {}", e.getMessage(), e);
        }
    }

    /**
     * Sanitizes the pageable object to ensure only allowed sorting fields are used.
     * Defaults to sorting by companyid if invalid fields are provided.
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
                ? Sort.by(Sort.Order.asc(DEFAULT_SORT_FIELD))
                : Sort.by(validOrders);

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), safeSort);
    }

    /**
     * Creates a sanitized pageable for public company listings.
     * Uses user-friendly default sorting (name) for public-facing APIs.
     *
     * @param pageable original pageable with possibly invalid sort fields
     * @return a sanitized pageable with user-friendly default sorting
     */
    public Pageable sanitizePageableForPublic(Pageable pageable) {
        List<Sort.Order> validOrders = pageable.getSort().stream()
                .filter(order -> ALLOWED_SORT_FIELDS.contains(order.getProperty().toLowerCase()))
                .toList();

        Sort safeSort = validOrders.isEmpty()
                ? Sort.by(Sort.Order.asc(PUBLIC_DEFAULT_SORT_FIELD))
                : Sort.by(validOrders);

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), safeSort);
    }


    private CompanyPublicDetailsDTO buildCompanyPublicDetailsDTO(Company company) {
        RatingResponse ratingResponse = getCompanyAverageRatingAndReviewCount(company.getCompanyid());
        Double averageRating = (ratingResponse.averageRating() != null) ? ratingResponse.averageRating() : 0.0;
        Integer reviewCount = (ratingResponse.reviewCount() != null) ? ratingResponse.reviewCount() : 0;
        PromotionStatus status = PromotionStatus.ACTIVE;
        LocalDateTime today = LocalDateTime.now(ZoneOffset.UTC);

        Promotion promotion = promotionRepository.findCurrentlyRunningPromotionsByCompanyId(company.getCompanyid(), status, today).getFirst();
        if (promotion == null) {
            promotion = Promotion.builder()
                    .discountValue(BigDecimal.ZERO)
                    .title("")
                    .build();
        }

        BigDecimal startPrice = company.getStartPrice() != null ? company.getStartPrice() : BigDecimal.ZERO;
        double newPrice = startPrice.doubleValue();

        newPrice -= newPrice * (promotion.getDiscountValue().floatValue() / 100);

        return CompanyPublicDetailsDTO.builder()
                .companyId(company.getCompanyid())
                .name(company.getName())
                .locationName(company.getLocationName())
                .latitude(company.getLatitude())
                .longitude(company.getLongitude())
                .contactInfo(company.getContactInfo())
                .logoUrl(company.getLogoUrl())
                .rentalRequirements(company.getRentalRequirements())
                .insuranceAndCoverage(company.getInsuranceCoverage())
                .fuelPolicy(company.getFuelPolicy())
                .additionalFees(company.getAdditionalFees())
                .cancellationPolicy(company.getCancellationPolicy())
                .operatingHours(company.getOperatingHours())
                .taxRate(company.getTaxRate() != null ? company.getTaxRate() : BigDecimal.ZERO)
                .startPrice(startPrice)
                .reviewCount(reviewCount)
                .averageRating(averageRating)
                .newPrice(newPrice)
                .discount(promotion.getDiscountValue().doubleValue())
                .specialOffer(promotion.getTitle())
                .build();
    }

    private RatingResponse getCompanyAverageRatingAndReviewCount(Long companyId) {
        try {
            return webClient.get()
                    .uri("/api/reviews/companies/{companyId}/ratings", companyId)
                    .retrieve()
                    .bodyToMono(RatingResponse.class)
                    .defaultIfEmpty(new RatingResponse(0.0, 0))
                    .block();
        } catch (Exception e) {
            throw new WebClientCallException(FAILED_TO_FETCH_AVERAGE_RATING + companyId);
        }
    }
}
