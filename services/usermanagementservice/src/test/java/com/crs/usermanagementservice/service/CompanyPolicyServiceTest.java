package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.*;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.PromotionRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CompanyPolicyServiceTest {

    @Mock
    private CompanyService companyService;

    @Mock
    private BusinessVerificationService businessVerificationService;

    @Mock
    private UserService userService;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private WebClient webClient;

    private CompanyPolicyService companyPolicyService;

    private RatingResponse ratingResponse;

    @Mock
    private PromotionRepository promotionRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        companyPolicyService = new CompanyPolicyService(companyService, businessVerificationService, userService, null, webClient, promotionRepository);
        companyPolicyService = spy(companyPolicyService);

        ratingResponse = new RatingResponse(4.5, 10);
    }

    @Test
    void testUpdateCompanyPoliciesWithCompanyIdSuccess() {
        Long companyId = 1L;
        String userEmail = "admin@test.com";
        Long adminId = 100L;
        CompanyPoliciesDTO policiesDTO = new CompanyPoliciesDTO(createTestRentalRequirements(), createTestInsuranceAndCoverage(), createTestFuelPolicy(), createTestAdditionalFees(), createTestCancellationPolicy(), createTestOperatingHours(), new BigDecimal("10.5"), new BigDecimal("50.0"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        Company savedCompany = createTestCompany();
        savedCompany.setCompanyid(companyId);
        savedCompany.setAdminid(adminId);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        when(companyService.save(any(Company.class))).thenReturn(savedCompany);
        CompanyDetailsResponseDTO result = companyPolicyService.updateCompanyPolicies(companyId, policiesDTO, securityUser);
        assertThat(result, notNullValue());
        assertThat(result.companyId(), equalTo(companyId));
        verify(userService, atLeast(1)).findByEmail(userEmail);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(businessVerificationService, atLeast(1)).findByCompanyId(companyId);
        verify(companyService, atLeast(1)).save(any(Company.class));
    }

    @Test
    void testUpdateCompanyPoliciesWithCompanyIdUnauthorizedAccess() {
        Long companyId = 1L;
        Long differentCompanyId = 2L;
        String userEmail = "admin@test.com";
        CompanyPoliciesDTO policiesDTO = new CompanyPoliciesDTO(createTestRentalRequirements(), createTestInsuranceAndCoverage(), createTestFuelPolicy(), createTestAdditionalFees(), createTestCancellationPolicy(), createTestOperatingHours(), new BigDecimal("10.5"), new BigDecimal("50.0"));
        SecurityUser securityUser = new SecurityUser(differentCompanyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertThrows(ValidationException.class, () -> companyPolicyService.updateCompanyPolicies(companyId, policiesDTO, securityUser));
    }


    @Test
    void testUpdateCompanyPoliciesWithCompanyIdAdminNotAuthorized() {
        Long companyId = 1L;
        String userEmail = "admin@test.com";
        Long adminId = 100L;
        Long differentAdminId = 200L;
        CompanyPoliciesDTO policiesDTO = new CompanyPoliciesDTO(createTestRentalRequirements(), createTestInsuranceAndCoverage(), createTestFuelPolicy(), createTestAdditionalFees(), createTestCancellationPolicy(), createTestOperatingHours(), new BigDecimal("10.5"), new BigDecimal("50.0"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        company.setAdminid(differentAdminId);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        assertThrows(ValidationException.class, () -> companyPolicyService.updateCompanyPolicies(companyId, policiesDTO, securityUser));
    }

    @Test
    void testUpdateCompanyPoliciesWithCompanyIdBusinessNotVerified() {
        Long companyId = 1L;
        String userEmail = "admin@test.com";
        Long adminId = 100L;
        CompanyPoliciesDTO policiesDTO = new CompanyPoliciesDTO(createTestRentalRequirements(), createTestInsuranceAndCoverage(), createTestFuelPolicy(), createTestAdditionalFees(), createTestCancellationPolicy(), createTestOperatingHours(), new BigDecimal("10.5"), new BigDecimal("50.0"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.PENDING);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        assertThrows(ValidationException.class, () -> companyPolicyService.updateCompanyPolicies(companyId, policiesDTO, securityUser));
    }

    @Test
    void testUpdateCompanyPoliciesWithCompanyIdBusinessVerificationNull() {
        Long companyId = 1L;
        String userEmail = "admin@test.com";
        Long adminId = 100L;
        CompanyPoliciesDTO policiesDTO = new CompanyPoliciesDTO(createTestRentalRequirements(), createTestInsuranceAndCoverage(), createTestFuelPolicy(), createTestAdditionalFees(), createTestCancellationPolicy(), createTestOperatingHours(), new BigDecimal("10.5"), new BigDecimal("50.0"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(null);
        assertThrows(ValidationException.class, () -> companyPolicyService.updateCompanyPolicies(companyId, policiesDTO, securityUser));
    }

    @Test
    void testUpdateCompanyPoliciesWithoutCompanyIdCompanyIdNotFound() {
        String userEmail = "admin@test.com";
        CompanyPoliciesDTO policiesDTO = new CompanyPoliciesDTO(createTestRentalRequirements(), createTestInsuranceAndCoverage(), createTestFuelPolicy(), createTestAdditionalFees(), createTestCancellationPolicy(), createTestOperatingHours(), new BigDecimal("10.5"), new BigDecimal("50.0"));
        SecurityUser securityUser = new SecurityUser(null, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertThrows(ValidationException.class, () -> companyPolicyService.updateCompanyPolicies(policiesDTO, securityUser));
    }

    @Test
    void testGetCompanyDetailsForAdminWithCompanyIdSuccess() {
        Long companyId = 1L;
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        CompanyDetailsResponseDTO result = companyPolicyService.getCompanyDetailsForAdmin(companyId, securityUser);
        assertThat(result, notNullValue());
        assertThat(result.companyId(), equalTo(companyId));
        verify(companyService, atLeast(1)).findById(companyId);
    }

    @Test
    void testGetCompanyDetailsForAdminWithCompanyIdSuperAdminAccess() {
        Long companyId = 1L;
        String userEmail = "superadmin@test.com";
        SecurityUser securityUser = new SecurityUser(2L, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        CompanyDetailsResponseDTO result = companyPolicyService.getCompanyDetailsForAdmin(companyId, securityUser);
        assertThat(result, notNullValue());
        assertThat(result.companyId(), equalTo(companyId));
        verify(companyService, atLeast(1)).findById(companyId);
    }

    @Test
    void testGetCompanyDetailsForAdminWithCompanyIdUnauthorizedAccess() {
        Long companyId = 1L;
        Long differentCompanyId = 2L;
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(differentCompanyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertThrows(ValidationException.class, () -> companyPolicyService.getCompanyDetailsForAdmin(companyId, securityUser));
    }

    @Test
    void testGetCompanyDetailsForAdminWithCompanyIdCompanyNotFound() {
        Long companyId = 1L;
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        when(companyService.findById(companyId)).thenReturn(Optional.empty());
        assertThrows(ValidationException.class, () -> companyPolicyService.getCompanyDetailsForAdmin(companyId, securityUser));
    }

    @Test
    void testGetCompanyDetailsForAdminWithoutCompanyIdSuccess() {
        Long companyId = 1L;
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        CompanyDetailsResponseDTO expectedResponse = createTestCompanyDetailsResponse();
        doReturn(expectedResponse).when(companyPolicyService).getCompanyDetailsForAdmin(companyId, securityUser);
        CompanyDetailsResponseDTO result = companyPolicyService.getCompanyDetailsForAdmin(securityUser);
        assertThat(result, notNullValue());
        verify(companyPolicyService, atLeast(1)).getCompanyDetailsForAdmin(companyId, securityUser);
    }

    @Test
    void testGetCompanyDetailsForAdminWithoutCompanyIdCompanyIdNotFound() {
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(null, userEmail, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertThrows(ValidationException.class, () -> companyPolicyService.getCompanyDetailsForAdmin(securityUser));
    }

    @Test
    void testGetCompanyPublicDetailsSuccess() {
        Long companyId = 1L;
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/companies/{companyId}/ratings", companyId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        CompanyPublicDetailsDTO result = companyPolicyService.getCompanyPublicDetails(companyId);
        assertThat(result, notNullValue());
        assertThat(result.companyId(), equalTo(companyId));
        verify(companyService, atLeast(1)).findById(companyId);
        verify(businessVerificationService, atLeast(1)).findByCompanyId(companyId);
    }

    @Test
    void testGetCompanyPublicDetailsCompanyNotFound() {
        Long companyId = 1L;
        when(companyService.findById(companyId)).thenReturn(Optional.empty());
        assertThrows(ValidationException.class, () -> companyPolicyService.getCompanyPublicDetails(companyId));
    }

    @Test
    void testGetCompanyPublicDetailsBusinessNotVerified() {
        Long companyId = 1L;
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.PENDING);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        assertThrows(ValidationException.class, () -> companyPolicyService.getCompanyPublicDetails(companyId));
    }

    @Test
    void testGetCompanyPublicDetailsBusinessVerificationNull() {
        Long companyId = 1L;
        Company company = createTestCompany();
        company.setCompanyid(companyId);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(null);
        assertThrows(ValidationException.class, () -> companyPolicyService.getCompanyPublicDetails(companyId));
    }

    @Test
    void testGetAllVerifiedCompaniesPublicDetailsWithPageableSuccess() {
        Sort sort = Sort.by(Sort.Direction.ASC, "name");
        Pageable pageable = PageRequest.of(0, 10, sort);
        List<Company> companies = new ArrayList<>();
        companies.add(createTestCompany());
        Page<Company> companyPage = new PageImpl<>(companies, pageable, 1);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/companies/{companyId}/ratings", companies.getFirst().getCompanyid())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        when(companyService.findByVerificationStatus(eq(Status.APPROVED), any(PaginationRequest.class))).thenReturn(companyPage);
        Page<CompanyPublicDetailsDTO> result = companyPolicyService.getAllVerifiedCompaniesPublicDetails(pageable);
        assertThat(result, notNullValue());
        assertThat(result.getContent().size(), equalTo(1));
        verify(companyService, atLeast(1)).findByVerificationStatus(eq(Status.APPROVED), any(PaginationRequest.class));
    }

    @Test
    void testGetAllVerifiedCompaniesPublicDetailsWithPageableEmptySort() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Company> companies = new ArrayList<>();
        companies.add(createTestCompany());
        Page<Company> companyPage = new PageImpl<>(companies, pageable, 1);
        when(companyService.findByVerificationStatus(eq(Status.APPROVED), any(PaginationRequest.class))).thenReturn(companyPage);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);

        when(requestHeadersUriSpec.uri("/api/reviews/companies/{companyId}/ratings", companies.getFirst().getCompanyid())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        Page<CompanyPublicDetailsDTO> result = companyPolicyService.getAllVerifiedCompaniesPublicDetails(pageable);
        assertThat(result, notNullValue());
        assertThat(result.getContent().size(), equalTo(1));
        verify(companyService, atLeast(1)).findByVerificationStatus(eq(Status.APPROVED), any(PaginationRequest.class));
    }

    @Test
    void testGetAllVerifiedCompaniesPublicDetailsWithPaginationRequestSuccess() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "name", "asc");
        List<Company> companies = new ArrayList<>();
        companies.add(createTestCompany());
        Page<Company> companyPage = new PageImpl<>(companies, PageRequest.of(0, 10), 1);
        when(companyService.findByVerificationStatus(Status.APPROVED, paginationRequest)).thenReturn(companyPage);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/companies/{companyId}/ratings", companies.getFirst().getCompanyid())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        Page<CompanyPublicDetailsDTO> result = companyPolicyService.getAllVerifiedCompaniesPublicDetails(paginationRequest);
        assertThat(result, notNullValue());
        assertThat(result.getContent().size(), equalTo(1));
        verify(companyService, atLeast(1)).findByVerificationStatus(Status.APPROVED, paginationRequest);
    }

    private Company createTestCompany() {
        Company company = new Company();
        company.setCompanyid(1L);
        company.setName("Test Company");
        company.setLocationName("Test Location");
        company.setLatitude(40.7128);
        company.setLongitude(-74.0060);
        company.setContactInfo("test@company.com");
        company.setBusinessRegDocumentUrl("https://example.com/doc");
        company.setLogoUrl("https://example.com/logo");
        company.setVerified(true);
        company.setAdminid(100L);
        company.setAdminEmail("admin@company.com");
        company.setRentalRequirements(createTestRentalRequirements());
        company.setInsuranceCoverage(createTestInsuranceAndCoverage());
        company.setFuelPolicy(createTestFuelPolicy());
        company.setAdditionalFees(createTestAdditionalFees());
        company.setCancellationPolicy(createTestCancellationPolicy());
        company.setOperatingHours(createTestOperatingHours());
        company.setTaxRate(new BigDecimal("10.5"));
        company.setStartPrice(new BigDecimal("50.0"));
        return company;
    }

    private CompanyDetailsResponseDTO createTestCompanyDetailsResponse() {
        return new CompanyDetailsResponseDTO(1L, "Test Company", "Test Location", 40.7128, -74.0060, "test@company.com", "https://example.com/doc", "https://example.com/logo", true, "admin@company.com", createTestRentalRequirements(), createTestInsuranceAndCoverage(), createTestFuelPolicy(), createTestAdditionalFees(), createTestCancellationPolicy(), createTestOperatingHours(), new BigDecimal("10.5"), new BigDecimal("50.0"));
    }

    private Map<String, Object> createTestRentalRequirements() {
        Map<String, Object> requirements = new HashMap<>();
        requirements.put("minAge", 21);
        requirements.put("licenseRequired", true);
        return requirements;
    }

    private Map<String, Object> createTestInsuranceAndCoverage() {
        Map<String, Object> insurance = new HashMap<>();
        insurance.put("coverage", "full");
        insurance.put("deductible", 500);
        return insurance;
    }

    private Map<String, Object> createTestFuelPolicy() {
        Map<String, Object> fuel = new HashMap<>();
        fuel.put("type", "full-to-full");
        fuel.put("prepaid", false);
        return fuel;
    }

    private Map<String, Object> createTestAdditionalFees() {
        Map<String, Object> fees = new HashMap<>();
        fees.put("cleaning", 25);
        fees.put("delivery", 50);
        return fees;
    }

    private Map<String, Object> createTestCancellationPolicy() {
        Map<String, Object> cancellation = new HashMap<>();
        cancellation.put("freeWindow", 24);
        cancellation.put("penalty", 50);
        return cancellation;
    }

    private Map<String, Object> createTestOperatingHours() {
        Map<String, Object> hours = new HashMap<>();
        hours.put("weekdays", "9:00-17:00");
        hours.put("weekends", "10:00-16:00");
        return hours;
    }
}
