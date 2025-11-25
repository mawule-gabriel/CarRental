package com.crs.usermanagementservice.controller;

import com.crs.usermanagementservice.dto.*;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS)
class UserManagementControllerTest {

    @Mock
    private UserManagementService userManagementService;

    @Mock
    private OutletManagementService outletManagementService;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private CompanyPolicyService companyPolicyService;

    @Mock
    private CustomerLicenseService customerLicenseService;

    @Mock
    private BusinessVerificationService businessVerificationService;

    @Mock
    private OutletService outletService;

    @Mock
    private PromotionService promotionService;

    @Mock
    private CompanyService companyService;

    private UserManagementController controller;

    private SecurityUser securityUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new UserManagementController(userManagementService, outletManagementService, employeeService, companyPolicyService, customerLicenseService, businessVerificationService, companyService, outletService, promotionService);
        Collection<SimpleGrantedAuthority> authorities = Arrays.asList(new SimpleGrantedAuthority("ROLE_SUPERADMIN"), new SimpleGrantedAuthority("ROLE_BUSINESSADMIN"), new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        securityUser = new SecurityUser(1L, "test@example.com", authorities);
    }

    @Test
    void testIsBusinessAdminVerified() {
        Long companyId = 1L;
        boolean expectedResult = true;
        doReturn(expectedResult).when(userManagementService).isBusinessAdminVerified(companyId, securityUser);
        ResponseEntity<Boolean> response = controller.isBusinessAdminVerified(companyId, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedResult));
        verify(userManagementService, atLeast(1)).isBusinessAdminVerified(companyId, securityUser);
    }

    @Test
    void testIsCustomerLicenseVerified() {
        Long userId = 1L;
        boolean expectedResult = true;
        doReturn(expectedResult).when(userManagementService).isCustomerLicenseVerified(userId, securityUser);
        ResponseEntity<Boolean> response = controller.isCustomerLicenseVerified(userId, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedResult));
        verify(userManagementService, atLeast(1)).isCustomerLicenseVerified(userId, securityUser);
    }

    @Test
    void testVerifyBusinessDocuments() {
        Long businessVerificationId = 1L;
        boolean approve = true;
        doNothing().when(userManagementService).verifyBusinessDocuments(businessVerificationId, approve, securityUser);
        ResponseEntity<Void> response = controller.verifyBusinessDocuments(businessVerificationId, approve, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.ACCEPTED));
        verify(userManagementService, atLeast(1)).verifyBusinessDocuments(businessVerificationId, approve, securityUser);
    }

    @Test
    void testVerifyCustomerLicense() {
        Long customerLicenseId = 1L;
        boolean approve = true;
        doNothing().when(userManagementService).verifyCustomerLicense(customerLicenseId, approve, securityUser);
        ResponseEntity<Void> response = controller.verifyCustomerLicense(customerLicenseId, approve, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.ACCEPTED));
        verify(userManagementService, atLeast(1)).verifyCustomerLicense(customerLicenseId, approve, securityUser);
    }

    @Test
    void testGetCompanyOutlets() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "id", "asc");
        CreatedOutletResponse outletResponse = new CreatedOutletResponse(1L, "Test Outlet", "BR001", "Location", 1.0, 2.0, "+1234567890", "Manager", "ACTIVE", "A");
        Page<CreatedOutletResponse> expectedPage = new PageImpl<>(List.of(outletResponse));
        doReturn(expectedPage).when(outletManagementService).getCompanyOutlets(paginationRequest, securityUser);
        ResponseEntity<Page<CreatedOutletResponse>> response = controller.getCompanyOutlets(paginationRequest, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedPage));
        verify(outletManagementService, atLeast(1)).getCompanyOutlets(paginationRequest, securityUser);
    }

    @Test
    void testCreateOutlet() {
        OutletRequestDTO request = new OutletRequestDTO("Test Outlet", "Location", 1.0, 2.0, "+1234567890", "Manager", "A");
        CreatedOutletResponse expectedResponse = new CreatedOutletResponse(1L, "Test Outlet", "BR001", "Location", 1.0, 2.0, "+1234567890", "Manager", "ACTIVE", "A");
        doReturn(expectedResponse).when(outletManagementService).createOutlet(request, securityUser);
        ResponseEntity<CreatedOutletResponse> response = controller.createOutlet(request, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.CREATED));
        assertThat(response.getBody(), equalTo(expectedResponse));
        verify(outletManagementService, atLeast(1)).createOutlet(request, securityUser);
    }

    @Test
    void testUpdateOutlet() {
        Long outletId = 1L;
        OutletUpdateDTO updateDTO = new OutletUpdateDTO("Updated Outlet", "Updated Location", 2.0, 3.0, "+1234567890", "Updated Manager", "ACTIVE", "A");
        CreatedOutletResponse expectedResponse = new CreatedOutletResponse(outletId, "Updated Outlet", "BR001", "Updated Location", 2.0, 3.0, "+1234567890", "Updated Manager", "ACTIVE", "A");
        doReturn(expectedResponse).when(outletManagementService).updateOutlet(outletId, updateDTO, securityUser);
        ResponseEntity<CreatedOutletResponse> response = controller.updateOutlet(outletId, updateDTO, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedResponse));
        verify(outletManagementService, atLeast(1)).updateOutlet(outletId, updateDTO, securityUser);
    }

    @Test
    void testDeleteOutletSuccess() {
        Long outletId = 1L;
        doReturn(true).when(outletManagementService).deleteOutlet(outletId, securityUser);
        ResponseEntity<String> response = controller.deleteOutlet(outletId, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo("Outlet successfully deleted"));
        verify(outletManagementService, atLeast(1)).deleteOutlet(outletId, securityUser);
    }

    @Test
    void testDeleteOutletFailure() {
        Long outletId = 1L;
        doReturn(false).when(outletManagementService).deleteOutlet(outletId, securityUser);
        ResponseEntity<String> response = controller.deleteOutlet(outletId, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.INTERNAL_SERVER_ERROR));
        assertThat(response.getBody(), equalTo("Failed to delete outlet"));
        verify(outletManagementService, atLeast(1)).deleteOutlet(outletId, securityUser);
    }

    @Test
    void testGetOutletsByEmployeeEmail() {
        CreatedOutletResponse outletResponse = new CreatedOutletResponse(1L, "Test Outlet", "BR001", "Location", 1.0, 2.0, "+1234567890", "Manager", "ACTIVE", "A");
        List<CreatedOutletResponse> expectedList = List.of(outletResponse);
        doReturn(expectedList).when(userManagementService).getOutletsByEmployeeEmail(securityUser.email());
        ResponseEntity<List<CreatedOutletResponse>> response = controller.getOutletsByEmployeeEmail(securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedList));
        verify(userManagementService, atLeast(1)).getOutletsByEmployeeEmail(securityUser.email());
    }

    @Test
    void testGetVerifiedCompanyById() {
        CompanyDetailsResponseDTO expectedResponse = new CompanyDetailsResponseDTO(1L, "Test Company", "Location", 1.0, 2.0, "contact", "doc.pdf", "logo.png", true, "admin@test.com", new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0));
        doReturn(expectedResponse).when(userManagementService).getVerifiedCompanyDetails(securityUser);
        ResponseEntity<CompanyDetailsResponseDTO> response = controller.getVerifiedCompanyById(securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedResponse));
        verify(userManagementService, atLeast(1)).getVerifiedCompanyDetails(securityUser);
    }

    @Test
    void testGetVerifiedCompanyByIdWithCompanyId() {
        Long companyId = 1L;
        CompanyDetailsResponseDTO expectedResponse = new CompanyDetailsResponseDTO(companyId, "Test Company", "Location", 1.0, 2.0, "contact", "doc.pdf", "logo.png", true, "admin@test.com", new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0));
        doReturn(expectedResponse).when(userManagementService).getVerifiedCompanyDetails(companyId, securityUser);
        ResponseEntity<CompanyDetailsResponseDTO> response = controller.getVerifiedCompanyById(companyId, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedResponse));
        verify(userManagementService, atLeast(1)).getVerifiedCompanyDetails(companyId, securityUser);
    }

    @Test
    void testGetCompanies() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "companyid", "asc");
        Company company = new Company();
        company.setCompanyid(1L);
        company.setName("Test Company");
        company.setLatitude(1.0);
        company.setLongitude(2.0);
        company.setVerified(true);
        company.setAdminEmail("admin@test.com");
        company.setTaxRate(BigDecimal.valueOf(10.0));
        company.setStartPrice(BigDecimal.valueOf(100.0));
        Page<Company> companiesPage = new PageImpl<>(List.of(company));
        doReturn(companiesPage).when(companyService).findAll(paginationRequest, securityUser);
        ResponseEntity<Page<CompanyDetailsResponseDTO>> response = controller.getCompanies(paginationRequest, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertNotNull(response.getBody());
        assertThat(response.getBody().getContent(), hasSize(1));
        verify(companyService, atLeast(1)).findAll(paginationRequest, securityUser);
    }

    @Test
    void testGetCompaniesByStatus() {
        Status status = Status.APPROVED;
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "companyid", "asc");
        Company company = new Company();
        company.setCompanyid(1L);
        company.setName("Test Company");
        company.setLatitude(1.0);
        company.setLongitude(2.0);
        company.setVerified(true);
        company.setAdminEmail("admin@test.com");
        company.setTaxRate(BigDecimal.valueOf(10.0));
        company.setStartPrice(BigDecimal.valueOf(100.0));
        Page<Company> companiesPage = new PageImpl<>(List.of(company));
        doReturn(companiesPage).when(companyService).findByVerificationStatus(status, paginationRequest, securityUser);
        ResponseEntity<Page<CompanyDetailsResponseDTO>> response = controller.getCompaniesByStatus(status, paginationRequest, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertNotNull(response.getBody());
        assertThat(response.getBody().getContent(), hasSize(1));
        verify(companyService, atLeast(1)).findByVerificationStatus(status, paginationRequest, securityUser);
    }

    @Test
    void testGetCompaniesSimple() {
        int page = 0;
        int size = 10;
        String sortBy = "companyid";
        String sortDir = "asc";
        Company company = new Company();
        company.setCompanyid(1L);
        company.setName("Test Company");
        company.setLatitude(1.0);
        company.setLongitude(2.0);
        company.setVerified(true);
        company.setAdminEmail("admin@test.com");
        company.setTaxRate(BigDecimal.valueOf(10.0));
        company.setStartPrice(BigDecimal.valueOf(100.0));
        Page<Company> companiesPage = new PageImpl<>(List.of(company));
        doReturn(companiesPage).when(companyService).findAll(any(PaginationRequest.class), eq(securityUser));
        ResponseEntity<Page<CompanyDetailsResponseDTO>> response = controller.getCompaniesSimple(page, size, sortBy, sortDir, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertNotNull(response.getBody());
        assertThat(response.getBody().getContent(), hasSize(1));
        verify(companyService, atLeast(1)).findAll(any(PaginationRequest.class), eq(securityUser));
    }

    @Test
    void testUploadLicense() {
        String licenseNumber = "LIC123456";
        String countryOfIssue = "USA";
        MultipartFile file = mock(MultipartFile.class);
        CustomerLicense expectedLicense = new CustomerLicense();
        expectedLicense.setCustomerlicenseid(1L);
        expectedLicense.setLicenseNumber(licenseNumber);
        expectedLicense.setCountryOfIssue(countryOfIssue);
        expectedLicense.setStatus(Status.PENDING);
        doReturn(expectedLicense).when(userManagementService).uploadLicense(licenseNumber, countryOfIssue, file, securityUser);
        ResponseEntity<CustomerLicense> response = controller.uploadLicense(licenseNumber, countryOfIssue, file, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.CREATED));
        assertThat(response.getBody(), equalTo(expectedLicense));
        verify(userManagementService, atLeast(1)).uploadLicense(licenseNumber, countryOfIssue, file, securityUser);
    }

    @Test
    void testGetBusinessVerificationRequestsByStatus() {
        String status = "PENDING";
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "id", "asc");
        BusinessVerificationResponse verificationResponse = mock(BusinessVerificationResponse.class);
        Page<BusinessVerificationResponse> expectedPage = new PageImpl<>(Collections.singletonList(verificationResponse));
        doReturn(expectedPage).when(businessVerificationService).getBusinessVerificationsByStatus(status, paginationRequest, securityUser);
        ResponseEntity<Page<BusinessVerificationResponse>> response = controller.getBusinessVerificationRequestsByStatus(status, paginationRequest, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedPage));
        verify(businessVerificationService, atLeast(1)).getBusinessVerificationsByStatus(status, paginationRequest, securityUser);
    }

    @Test
    void testGetAllBusinessVerificationRequests() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "id", "asc");
        BusinessVerificationResponse verificationResponse = mock(BusinessVerificationResponse.class);
        Page<BusinessVerificationResponse> expectedPage = new PageImpl<>(Collections.singletonList(verificationResponse));
        doReturn(expectedPage).when(businessVerificationService).getAllBusinessVerifications(paginationRequest, securityUser);
        ResponseEntity<Page<BusinessVerificationResponse>> response = controller.getAllBusinessVerificationRequests(paginationRequest, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedPage));
        verify(businessVerificationService, atLeast(1)).getAllBusinessVerifications(paginationRequest, securityUser);
    }

    @Test
    void testGetEmployeesByCompany() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "id", "asc");
        EmployeeDetailsDTO employeeDetails = mock(EmployeeDetailsDTO.class);
        Page<EmployeeDetailsDTO> expectedPage = new PageImpl<>(Collections.singletonList(employeeDetails));
        doReturn(expectedPage).when(employeeService).getEmployeesByCompany(paginationRequest, securityUser);
        ResponseEntity<Page<EmployeeDetailsDTO>> response = controller.getEmployeesByCompany(paginationRequest, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedPage));
        verify(employeeService, atLeast(1)).getEmployeesByCompany(paginationRequest, securityUser);
    }

    @Test
    void testRemoveEmployeeFromCompanySuccess() {
        Long employeeId = 1L;
        doReturn(true).when(employeeService).removeEmployeeFromCompany(employeeId, securityUser);
        ResponseEntity<String> response = controller.removeEmployeeFromCompany(employeeId, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo("Employee successfully removed from company"));
        verify(employeeService, atLeast(1)).removeEmployeeFromCompany(employeeId, securityUser);
    }

    @Test
    void testRemoveEmployeeFromCompanyFailure() {
        Long employeeId = 1L;
        doReturn(false).when(employeeService).removeEmployeeFromCompany(employeeId, securityUser);
        ResponseEntity<String> response = controller.removeEmployeeFromCompany(employeeId, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.INTERNAL_SERVER_ERROR));
        assertThat(response.getBody(), equalTo("Failed to remove employee"));
        verify(employeeService, atLeast(1)).removeEmployeeFromCompany(employeeId, securityUser);
    }

    @Test
    void testUpdateCompanyPolicies() {
        CompanyPoliciesDTO policiesDTO = new CompanyPoliciesDTO(new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0));
        CompanyDetailsResponseDTO expectedResponse = new CompanyDetailsResponseDTO(1L, "Test Company", "Location", 1.0, 2.0, "contact", "doc.pdf", "logo.png", true, "admin@test.com", new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0));
        doReturn(expectedResponse).when(companyPolicyService).updateCompanyPolicies(policiesDTO, securityUser);
        ResponseEntity<CompanyDetailsResponseDTO> response = controller.updateCompanyPolicies(policiesDTO, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedResponse));
        verify(companyPolicyService, atLeast(1)).updateCompanyPolicies(policiesDTO, securityUser);
    }

    @Test
    void testGetCompanyDetailsForAdmin() {
        CompanyDetailsResponseDTO expectedResponse = new CompanyDetailsResponseDTO(1L, "Test Company", "Location", 1.0, 2.0, "contact", "doc.pdf", "logo.png", true, "admin@test.com", new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0));
        doReturn(expectedResponse).when(companyPolicyService).getCompanyDetailsForAdmin(securityUser);
        ResponseEntity<CompanyDetailsResponseDTO> response = controller.getCompanyDetailsForAdmin(securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedResponse));
        verify(companyPolicyService, atLeast(1)).getCompanyDetailsForAdmin(securityUser);
    }

    @Test
    void testGetCompanyPublicDetails() {
        Long companyId = 1L;
        CompanyPublicDetailsDTO expectedResponse = new CompanyPublicDetailsDTO(companyId, "Test Company", "Location", 1.0, 2.0, "contact", "logo.png", new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0), null,null, null, null, null);
        doReturn(expectedResponse).when(companyPolicyService).getCompanyPublicDetails(companyId);
        ResponseEntity<CompanyPublicDetailsDTO> response = controller.getCompanyPublicDetails(companyId);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedResponse));
        verify(companyPolicyService, atLeast(1)).getCompanyPublicDetails(companyId);
    }

    @Test
    void testGetAllVerifiedCompaniesPublicDetails() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "id", "asc");
        CompanyPublicDetailsDTO publicDetails = new CompanyPublicDetailsDTO(1L, "Test Company", "Location", 1.0, 2.0, "contact", "logo.png", new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0), null, null, null, null, null);
        Page<CompanyPublicDetailsDTO> expectedPage = new PageImpl<>(List.of(publicDetails));
        doReturn(expectedPage).when(companyPolicyService).getAllVerifiedCompaniesPublicDetails(paginationRequest);
        ResponseEntity<Page<CompanyPublicDetailsDTO>> response = controller.getAllVerifiedCompaniesPublicDetails(paginationRequest);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedPage));
        verify(companyPolicyService, atLeast(1)).getAllVerifiedCompaniesPublicDetails(paginationRequest);
    }

    @Test
    void testGetAllLicenses() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "customerLicenseId", "asc");
        CustomerLicenseDTO licenseDTO = mock(CustomerLicenseDTO.class);
        Page<CustomerLicenseDTO> expectedPage = new PageImpl<>(Collections.singletonList(licenseDTO));
        doReturn(expectedPage).when(customerLicenseService).getAllLicenses(any(), eq(securityUser));
        ResponseEntity<Page<CustomerLicenseDTO>> response = controller.getAllLicenses(paginationRequest, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedPage));
        verify(customerLicenseService, atLeast(1)).getAllLicenses(any(), eq(securityUser));
    }

    @Test
    void testGetLicensesByStatus() {
        Status status = Status.APPROVED;
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "customerLicenseId", "asc");
        CustomerLicenseDTO licenseDTO = mock(CustomerLicenseDTO.class);
        Page<CustomerLicenseDTO> expectedPage = new PageImpl<>(Collections.singletonList(licenseDTO));
        doReturn(expectedPage).when(customerLicenseService).getLicensesByStatus(eq(status), any(), eq(securityUser));
        ResponseEntity<Page<CustomerLicenseDTO>> response = controller.getLicensesByStatus(status, paginationRequest, securityUser);
        assertThat(response.getStatusCode(), equalTo(HttpStatus.OK));
        assertThat(response.getBody(), equalTo(expectedPage));
        verify(customerLicenseService, atLeast(1)).getLicensesByStatus(eq(status), any(), eq(securityUser));
    }

    @Test
    void testGetCompaniesByCarSearch() {
        Set<Long> outletIds = new HashSet<>(Arrays.asList(1L, 2L));
        Pageable pageable = PageRequest.of(0, 10);
        CompanyPublicDetailsDTO publicDetails = new CompanyPublicDetailsDTO(1L, "Test Company",
                "Location", 1.0, 2.0, "contact", "logo.png", new HashMap<>(),
                new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(),
                BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0), null, null, null, null, null);
        Page<CompanyPublicDetailsDTO> expectedPage = new PageImpl<>(List.of(publicDetails), pageable, 1);
        doReturn(expectedPage).when(companyService).getCompaniesByCarSearch(outletIds, pageable);
        Page<CompanyPublicDetailsDTO> response = controller.getCompaniesByCarSearch(outletIds, pageable);
        assertNotNull(response);
        assertThat(response.getContent(), hasSize(1));
        assertThat(response, equalTo(expectedPage));
        verify(companyService, atLeast(1)).getCompaniesByCarSearch(outletIds, pageable);
    }
}
