package com.crs.usermanagementservice.controller;

import com.crs.usermanagementservice.dto.*;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.enums.PromotionStatus;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/management")
@Tag(name = "User Management", description = "APIs for managing users, companies, and business verifications")
public class UserManagementController {

    private final UserManagementService userManagementService;
    private final OutletManagementService outletManagementService;
    private final EmployeeService employeeService;
    private final CompanyPolicyService companyPolicyService;
    private final CustomerLicenseService customerLicenseService;
    private final BusinessVerificationService businessVerificationService;
    private final CompanyService companyService;
    private final OutletService outletService;
    private final PromotionService promotionService;

    @Operation(summary = "Check if business admin is verified")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/business-admin/verified/{companyId}")
    public ResponseEntity<Boolean> isBusinessAdminVerified(
            @PathVariable Long companyId,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(userManagementService.isBusinessAdminVerified(companyId, securityUser));
    }

    @Operation(summary = "Check if customer license is verified")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/customer/verified/{userId}")
    public ResponseEntity<Boolean> isCustomerLicenseVerified(
            @PathVariable Long userId,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(userManagementService.isCustomerLicenseVerified(userId, securityUser));
    }

    @Operation(summary = "Verify business documents")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @PutMapping("/business-verification/{businessVerificationId}")
    public ResponseEntity<Void> verifyBusinessDocuments(
            @PathVariable Long businessVerificationId,
            @RequestParam boolean approve,
            @AuthenticationPrincipal SecurityUser securityUser) {
        userManagementService.verifyBusinessDocuments(businessVerificationId, approve, securityUser);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Verify customer license")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @PutMapping("/customer-license/{customerLicenseId}")
    public ResponseEntity<Void> verifyCustomerLicense(
            @PathVariable Long customerLicenseId,
            @RequestParam boolean approve,
            @AuthenticationPrincipal SecurityUser securityUser) {
        userManagementService.verifyCustomerLicense(customerLicenseId, approve, securityUser);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Get all outlets for current company with pagination and sorting")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @GetMapping("/company/outlets")
    public ResponseEntity<Page<CreatedOutletResponse>> getCompanyOutlets(
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(outletManagementService.getCompanyOutlets(paginationRequest, securityUser));
    }

    @Operation(summary = "Create a new outlet")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @PostMapping("/outlet")
    public ResponseEntity<CreatedOutletResponse> createOutlet(
            @Valid @RequestBody OutletRequestDTO request,
            @AuthenticationPrincipal SecurityUser securityUser) {
        CreatedOutletResponse response = outletManagementService.createOutlet(request, securityUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update outlet details")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @PutMapping("/outlet/{outletId}")
    public ResponseEntity<CreatedOutletResponse> updateOutlet(
            @PathVariable Long outletId,
            @Valid @RequestBody OutletUpdateDTO updateDTO,
            @AuthenticationPrincipal SecurityUser securityUser) {
        CreatedOutletResponse response = outletManagementService.updateOutlet(outletId, updateDTO, securityUser);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete an outlet")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @DeleteMapping("/outlet/{outletId}")
    public ResponseEntity<String> deleteOutlet(
            @PathVariable Long outletId,
            @AuthenticationPrincipal SecurityUser securityUser) {
        boolean success = outletManagementService.deleteOutlet(outletId, securityUser);
        return success
                ? ResponseEntity.ok("Outlet successfully deleted")
                : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete outlet");
    }

    @Operation(summary = "Get outlets by employee email")
    @PreAuthorize("hasAnyRole('BUSINESSADMIN', 'EMPLOYEE')")
    @GetMapping("/employee/outlets")
    public ResponseEntity<List<CreatedOutletResponse>> getOutletsByEmployeeEmail(
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(userManagementService.getOutletsByEmployeeEmail(securityUser.email()));
    }

    @Operation(summary = "Get verified company details")
    @PreAuthorize("hasAnyRole('BUSINESSADMIN', 'CUSTOMER', 'SUPERADMIN')")
    @GetMapping("/company")
    public ResponseEntity<CompanyDetailsResponseDTO> getVerifiedCompanyById(
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(userManagementService.getVerifiedCompanyDetails(securityUser));
    }

    @Operation(summary = "Get verified company by ID (for cross-company access)")
    @PreAuthorize("hasAnyRole('BUSINESSADMIN', 'CUSTOMER', 'SUPERADMIN')")
    @GetMapping("/company/{companyId}")
    public ResponseEntity<CompanyDetailsResponseDTO> getVerifiedCompanyById(
            @PathVariable Long companyId,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(userManagementService.getVerifiedCompanyDetails(companyId, securityUser));
    }

    @Operation(summary = "Get all companies with pagination")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/companies")
    public ResponseEntity<Page<CompanyDetailsResponseDTO>> getCompanies(
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        Page<Company> companies = companyService.findAll(paginationRequest, securityUser);
        Page<CompanyDetailsResponseDTO> response = companies.map(CompanyDetailsResponseDTO::fromCompany);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get companies by status with pagination")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/companies/status/{status}")
    public ResponseEntity<Page<CompanyDetailsResponseDTO>> getCompaniesByStatus(
            @PathVariable Status status,
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        Page<Company> companies = companyService.findByVerificationStatus(status, paginationRequest, securityUser);
        Page<CompanyDetailsResponseDTO> response = companies.map(CompanyDetailsResponseDTO::fromCompany);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get all companies (basic pagination)")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/companies/simple")
    public ResponseEntity<Page<CompanyDetailsResponseDTO>> getCompaniesSimple(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "companyid") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @AuthenticationPrincipal SecurityUser securityUser) {

        PaginationRequest paginationRequest = new PaginationRequest(page, size, sortBy, sortDir);
        Page<Company> companies = companyService.findAll(paginationRequest, securityUser);
        Page<CompanyDetailsResponseDTO> response = companies.map(CompanyDetailsResponseDTO::fromCompany);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Upload or update customer license")
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping(value = "/customer/license", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CustomerLicense> uploadLicense(
            @RequestParam("licenseNumber") String licenseNumber,
            @RequestParam("countryOfIssue") String countryOfIssue,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal SecurityUser securityUser) {
        CustomerLicense license = userManagementService.uploadLicense(licenseNumber, countryOfIssue, file, securityUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(license);
    }

    @Operation(summary = "Get business verification request submissions by status with pagination")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/company/verifications-requests/status/{status}")
    public ResponseEntity<Page<BusinessVerificationResponse>> getBusinessVerificationRequestsByStatus(
            @PathVariable String status,
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(businessVerificationService.getBusinessVerificationsByStatus(
                status,
                paginationRequest,
                securityUser));
    }

    @Operation(summary = "Get all business verification requests with pagination")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/company/verifications-requests")
    public ResponseEntity<Page<BusinessVerificationResponse>> getAllBusinessVerificationRequests(
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(businessVerificationService.getAllBusinessVerifications(
                paginationRequest,
                securityUser));
    }

    @Operation(summary = "Get employees by company with pagination")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @GetMapping("/company/employees")
    public ResponseEntity<Page<EmployeeDetailsDTO>> getEmployeesByCompany(
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(employeeService.getEmployeesByCompany(paginationRequest, securityUser));
    }

    @Operation(summary = "Remove employee from company")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @DeleteMapping("/employee/{employeeId}")
    public ResponseEntity<String> removeEmployeeFromCompany(
            @PathVariable Long employeeId,
            @AuthenticationPrincipal SecurityUser securityUser) {
        boolean success = employeeService.removeEmployeeFromCompany(employeeId, securityUser);
        return success
                ? ResponseEntity.ok("Employee successfully removed from company")
                : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to remove employee");
    }

    @Operation(summary = "Update company policies and details")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @PutMapping("/company/policies")
    public ResponseEntity<CompanyDetailsResponseDTO> updateCompanyPolicies(
            @Valid @RequestBody CompanyPoliciesDTO policiesDTO,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(companyPolicyService.updateCompanyPolicies(policiesDTO, securityUser));
    }

    @Operation(summary = "Get company details including policies (Admin)")
    @PreAuthorize("hasAnyRole('BUSINESSADMIN', 'SUPERADMIN')")
    @GetMapping("/admin/company/details")
    public ResponseEntity<CompanyDetailsResponseDTO> getCompanyDetailsForAdmin(
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(companyPolicyService.getCompanyDetailsForAdmin(securityUser));
    }

    @Operation(summary = "Get company public details")
    @GetMapping("/public/company/{companyId}")
    public ResponseEntity<CompanyPublicDetailsDTO> getCompanyPublicDetails(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(companyPolicyService.getCompanyPublicDetails(companyId));
    }

    @Operation(summary = "Get all verified companies with public details with pagination")
    @GetMapping("/public/companies")
    public ResponseEntity<Page<CompanyPublicDetailsDTO>> getAllVerifiedCompaniesPublicDetails(
            @ModelAttribute PaginationRequest paginationRequest) {
        return ResponseEntity.ok(companyPolicyService.getAllVerifiedCompaniesPublicDetails(paginationRequest));
    }

    @Operation(summary = "Get all customer licenses with pagination")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/customer/licenses")
    public ResponseEntity<Page<CustomerLicenseDTO>> getAllLicenses(
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(customerLicenseService.getAllLicenses(
                paginationRequest.toPageable("customerlicenseid"),
                securityUser));
    }

    @Operation(summary = "Get customer licenses by status with pagination")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/customer/licenses/status")
    public ResponseEntity<Page<CustomerLicenseDTO>> getLicensesByStatus(
            @RequestParam Status status,
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(customerLicenseService.getLicensesByStatus(
                status,
                paginationRequest.toPageable("customerlicenseid"),
                securityUser));
    }

    @Operation(summary = "Update customer profile picture")
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping(value = "/customer/profile/picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CustomerProfileResponse> updateProfilePicture(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(userManagementService.updateProfilePicture(file, securityUser));
    }

    @Operation(summary = "Update customer profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/customer/profile")
    public ResponseEntity<CustomerProfileResponse> updateCustomerProfile(
            @Valid @RequestBody CustomerProfileUpdateRequest request,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(userManagementService.updateCustomerProfile(request, securityUser));
    }

    @Operation(summary = "Get customer profile details")
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/profile")
    public ResponseEntity<CustomerProfileResponse> getCustomerProfile(
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(userManagementService.getCustomerProfile(securityUser));
    }

    @Operation(summary = "Get company outlet ids")
    @GetMapping("/company/outlets/{companyId}")
    CompanyOutletIdsResponse getCompanyOutletIds(@PathVariable("companyId") Long companyId) {
        return outletService.getCompanyOutletIds(companyId);
    }

    /**
     * Exposed endpoint that returns a page of companies that have vehicles that match the search criteria.
     *
     * @param outletIds Set of outlet IDs to filter companies by
     * @author Edem
     */
    @GetMapping("/companies/car-search")
    @ResponseStatus(HttpStatus.OK)
    Page<CompanyPublicDetailsDTO> getCompaniesByCarSearch(@RequestParam Set<Long> outletIds, Pageable pageable) {
        return companyService.getCompaniesByCarSearch(outletIds, pageable);
    }

    @Operation(summary = "Create a new promotion")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @PostMapping("/promotion")
    public ResponseEntity<PromotionResponseDTO> createPromotion(
            @Valid @RequestBody PromotionRequestDTO request,
            @AuthenticationPrincipal SecurityUser securityUser) {
        PromotionResponseDTO response = promotionService.createPromotion(request, securityUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get all promotions for current company with pagination")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @GetMapping("/company/promotions")
    public ResponseEntity<Page<PromotionResponseDTO>> getCompanyPromotions(
            @ModelAttribute PaginationRequest paginationRequest,
            @AuthenticationPrincipal SecurityUser securityUser) {
        return ResponseEntity.ok(promotionService.getCompanyPromotions(paginationRequest, securityUser));
    }

    @Operation(summary = "Get active promotions by company ID (public endpoint)")
    @GetMapping("/public/company/{companyId}/promotions/active")
    public ResponseEntity<List<PromotionResponseDTO>> getActivePromotionsByCompanyId(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(promotionService.getActivePromotionsByCompanyId(companyId));
    }

    @Operation(summary = "Get currently running promotions by company ID (public endpoint)")
    @GetMapping("/public/company/{companyId}/promotions/running")
    public ResponseEntity<List<PromotionResponseDTO>> getCurrentlyRunningPromotionsByCompanyId(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(promotionService.getCurrentlyRunningPromotionsByCompanyId(companyId));
    }

    @Operation(summary = "Get currently running promotions by outlet ID (public endpoint)")
    @GetMapping("/public/outlet/{outletId}/promotions/running")
    public ResponseEntity<Optional<CompanyPromotionDto>> getCurrentlyRunningPromotionsByOutletId(
            @PathVariable Long outletId, BigDecimal bookingCost) {
        return ResponseEntity.ok(promotionService.getRunningPromotionInfo(outletId, bookingCost));
    }

    @Operation(summary = "Update promotion status")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @PutMapping("/promotion/{promotionId}/status")
    public ResponseEntity<PromotionResponseDTO> updatePromotionStatus(
            @PathVariable Long promotionId,
            @RequestParam PromotionStatus status,
            @AuthenticationPrincipal SecurityUser securityUser) {
        PromotionResponseDTO response = promotionService.updatePromotionStatus(promotionId, status, securityUser);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete a promotion")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @DeleteMapping("/promotion/{promotionId}")
    public ResponseEntity<Void> deletePromotion(
            @PathVariable Long promotionId,
            @AuthenticationPrincipal SecurityUser securityUser) {

        promotionService.deletePromotion(promotionId, securityUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * Exposed endpoint that returns the location details of an outlet to be added to a vehicle
     * @param outletId the ID of the outlet
     * @author Edem
     */
    @ResponseStatus(HttpStatus.ACCEPTED)
    @GetMapping("/outlets/{outletId}/location")
    public String getOutletLocation(@PathVariable("outletId") Long outletId){
        return outletService.findOutletLocation(outletId);
    }

    /**
     * Endpoint that returns the outlet details of a business admin's outlets
     * @param securityUser the authenticated business admin
     * @author Edem
     */
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @GetMapping("/company/outlet-details")
    List<CompanyOutletsDetails> getCompanyOutletsDetails(@AuthenticationPrincipal SecurityUser securityUser) {
        return outletService.getCompanyOutletsDetails(securityUser);
    }
}
