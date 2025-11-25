package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.*;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.Promotion;
import com.crs.usermanagementservice.enums.PromotionStatus;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.exception.WebClientCallException;
import com.crs.usermanagementservice.repository.PromotionRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.crs.usermanagementservice.util.Constants.*;

/**
 * Service class for managing company policies and company-related details.
 * Handles updating company policies, retrieving company details for admins,
 * and fetching public company details.
 */
@Service
public class CompanyPolicyService {
    private static final Logger LOG = LoggerFactory.getLogger(CompanyPolicyService.class);

    private final CompanyService companyService;
    private final BusinessVerificationService businessVerificationService;
    private final UserService userService;
    private final WebClient webClient;
    private final PromotionRepository promotionRepository;


    private final CompanyPolicyService self;

    public CompanyPolicyService(CompanyService companyService,
                                BusinessVerificationService businessVerificationService,
                                UserService userService,
                                @Lazy CompanyPolicyService self,
                                WebClient webClient,
                                PromotionRepository promotionRepository) {
        this.companyService = companyService;
        this.businessVerificationService = businessVerificationService;
        this.userService = userService;
        this.self = self;
        this.webClient = webClient;
        this.promotionRepository = promotionRepository;
    }

    /**
     * Updates the policies of a company identified by its ID.
     * Validates the user's access and ensures the company is verified before updating policies.
     *
     * @param companyId    the ID of the company to update
     * @param policiesDTO  the new policies to set
     * @param securityUser the authenticated user's security context
     * @return updated company details response DTO
     * @throws ValidationException if access is unauthorized or company is not verified
     */
    @Transactional
    public CompanyDetailsResponseDTO updateCompanyPolicies(Long companyId, CompanyPoliciesDTO policiesDTO, SecurityUser securityUser) {
        LOG.info("Starting policy update for company ID: {}", companyId);

        validateCompanyAccess(companyId, securityUser, "policy update");
        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        Company company = findCompanyById(companyId, "policy update");

        if (!company.getAdminid().equals(adminId)) {
            LOG.warn("Admin authorization failed - Admin ID {} attempted policy update for company ID: {}", adminId, companyId);
            throw new ValidationException(UNAUTHORIZED_ACCESS);
        }

        BusinessVerification verification = businessVerificationService.findByCompanyId(companyId);
        if (verification == null || verification.getStatus() != Status.APPROVED) {
            LOG.warn(POLICY_UPDATE_UNVERIFIED, companyId);
            throw new ValidationException(BUSINESS_NOT_VERIFIED);
        }

        updateCompanyPolicyFields(company, policiesDTO);
        Company savedCompany = companyService.save(company);

        LOG.info("Successfully completed policy update for company ID: {}", companyId);
        return CompanyDetailsResponseDTO.fromCompany(savedCompany);
    }

    /**
     * Updates the policies of the company associated with the given security user.
     * This method retrieves the company ID from the security context and calls the
     * updateCompanyPolicies method with that ID.
     *
     * @param policiesDTO  the new policies to set
     * @param securityUser the authenticated user's security context
     * @return updated company details response DTO
     * @throws ValidationException if company ID is not found in context
     */
    @Transactional
    public CompanyDetailsResponseDTO updateCompanyPolicies(CompanyPoliciesDTO policiesDTO, SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException(COMPANY_ID_NOT_FOUND_IN_CONTEXT);
        }
        return self.updateCompanyPolicies(companyId, policiesDTO, securityUser);
    }

    /**
     * Retrieves company details for an admin user by company ID.
     * Validates the user's access and retrieves the company details.
     *
     * @param companyId    the ID of the company to retrieve
     * @param securityUser the authenticated user's security context
     * @return company details response DTO
     * @throws ValidationException if access is unauthorized or company is not found
     */
    public CompanyDetailsResponseDTO getCompanyDetailsForAdmin(Long companyId, SecurityUser securityUser) {
        LOG.info("Retrieving admin company details for company ID: {}", companyId);

        if (securityUser.grantedAuthorities().stream().noneMatch(auth -> auth.getAuthority().equals("ROLE_SUPERADMIN"))) {
            validateCompanyAccess(companyId, securityUser, "admin details retrieval");
        }

        Company company = findCompanyById(companyId, "admin details retrieval");
        return CompanyDetailsResponseDTO.fromCompany(company);
    }

    /**
     * Retrieves company details for the admin user associated with the given security user.
     * This method retrieves the company ID from the security context and calls the
     * getCompanyDetailsForAdmin method with that ID.
     *
     * @param securityUser the authenticated user's security context
     * @return company details response DTO
     * @throws ValidationException if company ID is not found in context
     */
    public CompanyDetailsResponseDTO getCompanyDetailsForAdmin(SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException(COMPANY_ID_NOT_FOUND_IN_CONTEXT);
        }
        return getCompanyDetailsForAdmin(companyId, securityUser);
    }

    /**
     * Retrieves public company details by company ID.
     * Validates that the company is verified before returning public details.
     *
     * @param companyId the ID of the company to retrieve
     * @return public company details DTO
     * @throws ValidationException if the company is not found or not verified
     */
    public CompanyPublicDetailsDTO getCompanyPublicDetails(Long companyId) {
        LOG.info("Retrieving public company details for company ID: {}", companyId);

        Company company = findCompanyById(companyId, "public details retrieval");

        BusinessVerification verification = businessVerificationService.findByCompanyId(companyId);
        if (verification == null || verification.getStatus() != Status.APPROVED) {
            LOG.warn(ACCESS_UNVERIFIED_COMPANY, companyId);
            throw new ValidationException(COMPANY_NOT_FOUND_OR_NOT_VERIFIED);
        }

        return buildCompanyPublicDetailsDTO(company);
    }

    /**
     * Retrieves paginated public details of all verified companies.
     * This method fetches companies with an approved verification status and maps them to public details DTOs.
     *
     * @param pageable pagination information
     * @return a page of public company details DTOs
     */
    public Page<CompanyPublicDetailsDTO> getAllVerifiedCompaniesPublicDetails(Pageable pageable) {
        LOG.info("Retrieving paginated verified companies with public details - page: {}, size: {}",
                pageable.getPageNumber(), pageable.getPageSize());

        PaginationRequest paginationRequest = new PaginationRequest(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort().isEmpty() ? "name" : pageable.getSort().iterator().next().getProperty(),
                pageable.getSort().isEmpty() ? "asc" : pageable.getSort().iterator().next().getDirection().name().toLowerCase()
        );

        return companyService.findByVerificationStatus(Status.APPROVED, paginationRequest)
                .map(this::buildCompanyPublicDetailsDTO);
    }

    /**
     * Retrieves paginated public details of all verified companies using PaginationRequest.
     * This method provides a convenience method to call the paginated version with PaginationRequest.
     *
     * @param paginationRequest the pagination request containing page, size, sort info
     * @return a page of public company details DTOs
     */
    public Page<CompanyPublicDetailsDTO> getAllVerifiedCompaniesPublicDetails(PaginationRequest paginationRequest) {
        return companyService.findByVerificationStatus(Status.APPROVED, paginationRequest)
                .map(this::buildCompanyPublicDetailsDTO);
    }

    /**
     * Retrieves paginated public details of all verified companies.
     * This method provides a convenience method to call the paginated version with default page and size.
     *
     * @param page the page number to retrieve
     * @param size the number of records per page
     * @return a page of public company details DTOs
     */
    public Page<CompanyPublicDetailsDTO> getAllVerifiedCompaniesPublicDetails(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return getAllVerifiedCompaniesPublicDetails(pageable);
    }

    private CompanyPublicDetailsDTO buildCompanyPublicDetailsDTO(Company company) {
        RatingResponse ratingResponse = getCompanyAverageRatingAndReviewCount(company.getCompanyid());
        Double averageRating = (ratingResponse.averageRating() != null) ? ratingResponse.averageRating() : 0.0;
        Integer reviewCount = (ratingResponse.reviewCount() != null) ? ratingResponse.reviewCount() : 0;
        PromotionStatus status = PromotionStatus.ACTIVE;
        LocalDateTime today = LocalDateTime.now(ZoneOffset.UTC);

        List<Promotion> promotions = promotionRepository.findCurrentlyRunningPromotionsByCompanyId(company.getCompanyid(), status, today);
        Promotion promotion = promotions.isEmpty() ? null : promotions.getFirst();

        BigDecimal startPrice = company.getStartPrice() != null ? company.getStartPrice() : BigDecimal.ZERO;
        double newPrice = startPrice.doubleValue();
        double discount;
        String specialOffer;

        if (promotion != null) {
            newPrice -= newPrice * (promotion.getDiscountValue().floatValue() / 100);
            discount = promotion.getDiscountValue().doubleValue();
            specialOffer = promotion.getTitle();
        } else {
            newPrice = 1.0;
            discount = 1.0;
            specialOffer = "";
        }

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
                .discount(discount)
                .specialOffer(specialOffer)
                .build();
    }

    /**
     * Validates that the requesting user has access to the specified company.
     * Logs unauthorized access attempts and throws a ValidationException if access is denied.
     *
     * @param companyId    the ID of the company to validate
     * @param securityUser the security user making the request
     * @param operation    the operation being performed (for logging purposes)
     * @throws ValidationException if access is unauthorized
     */
    private void validateCompanyAccess(Long companyId, SecurityUser securityUser, String operation) {
        if (!companyId.equals(securityUser.companyId())) {
            LOG.warn("Access denied for {} - User {} attempted to access company ID: {}",
                    operation, securityUser.email(), companyId);
            throw new ValidationException(UNAUTHORIZED_ACCESS);
        }
    }

    /**
     * Finds a company by its ID and logs an error if not found.
     * Throws a ValidationException if the company does not exist.
     *
     * @param companyId the ID of the company to find
     * @param operation the operation being performed (for logging purposes)
     * @return the found Company entity
     * @throws ValidationException if the company is not found
     */
    private Company findCompanyById(Long companyId, String operation) {
        return companyService.findById(companyId)
                .orElseThrow(() -> {
                    LOG.error("Company not found during {} - Company ID: {}", operation, companyId);
                    return new ValidationException(COMPANY_NOT_FOUND);
                });
    }

    /**
     * Updates the fields of a company with the provided policies DTO.
     * This method sets various policy-related fields in the company entity.
     *
     * @param company     the company entity to update
     * @param policiesDTO the DTO containing new policy values
     */
    private void updateCompanyPolicyFields(Company company, CompanyPoliciesDTO policiesDTO) {
        company.setRentalRequirements(policiesDTO.rentalRequirements());
        company.setInsuranceCoverage(policiesDTO.insuranceAndCoverage());
        company.setFuelPolicy(policiesDTO.fuelPolicy());
        company.setAdditionalFees(policiesDTO.additionalFees());
        company.setCancellationPolicy(policiesDTO.cancellationPolicy());
        company.setOperatingHours(policiesDTO.operatingHours());
        company.setTaxRate(policiesDTO.taxRate());
        company.setStartPrice(policiesDTO.startPrice());
    }


    private RatingResponse getCompanyAverageRatingAndReviewCount(Long companyId) {
        LOG.info("Fetching average rating and review count for company ID: {}", companyId);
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
