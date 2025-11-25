package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CompanyDetailsResponseDTO;
import com.crs.usermanagementservice.dto.CreatedOutletResponse;
import com.crs.usermanagementservice.dto.LicenseUploadRequest;
import com.crs.usermanagementservice.entity.*;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.UserNotFoundException;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.exception.VerificationRequestDoesNotExistException;
import com.crs.usermanagementservice.repository.CustomerLicenseRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Timeout(10)
class UserManagementServiceTest {

    @Mock
    private BusinessVerificationService businessVerificationService;

    @Mock
    private CustomerLicenseRepository customerLicenseRepository;

    @Mock
    private CompanyService companyService;

    @Mock
    private OutletService outletService;

    @Mock
    private EmailService emailService;

    @Mock
    private LicenseUploadService licenseUploadService;

    @Mock
    private UserOutletService userOutletService;

    @Mock
    private UserService userService;

    @Mock
    private SqsProducer sqsProducer;

    @Mock
    private CustomerLicenseService customerLicenseService;

    @Mock
    private ProfilePictureService profilePictureService;

    private UserManagementService userManagementService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userManagementService = spy(new UserManagementService(businessVerificationService, customerLicenseRepository, companyService, outletService, emailService, licenseUploadService, userOutletService, userService, sqsProducer, customerLicenseService, profilePictureService));
    }

    @Test
    void isBusinessAdminVerifiedShouldReturnTrueWhenApprovedVerificationExistsAndSuperAdmin() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(2L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        verification.setCompany(company);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        boolean result = userManagementService.isBusinessAdminVerified(companyId, securityUser);
        assertTrue(result);
        verify(businessVerificationService).findByCompanyId(companyId);
    }

    @Test
    void isBusinessAdminVerifiedShouldReturnTrueWhenApprovedVerificationExistsAndMatchingCompanyId() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(companyId, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = new Company();
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        verification.setCompany(company);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        boolean result = userManagementService.isBusinessAdminVerified(companyId, securityUser);
        assertTrue(result);
        verify(businessVerificationService).findByCompanyId(companyId);
    }

    @Test
    void isBusinessAdminVerifiedShouldThrowValidationExceptionWhenUnauthorizedAccess() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(2L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        ValidationException exception = assertThrows(ValidationException.class, () -> userManagementService.isBusinessAdminVerified(companyId, securityUser));
        assertThat(exception.getMessage(), containsString("UNAUTHORIZED_ACCESS"));
    }

    @Test
    void isBusinessAdminVerifiedShouldThrowExceptionWhenVerificationNotFound() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(companyId, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(null);
        assertThrows(VerificationRequestDoesNotExistException.class, () -> userManagementService.isBusinessAdminVerified(companyId, securityUser));
    }

    @Test
    void isBusinessAdminVerifiedShouldReturnFalseAndSendEmailWhenNotApproved() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(companyId, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = new Company();
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.PENDING);
        verification.setCompany(company);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        boolean result = userManagementService.isBusinessAdminVerified(companyId, securityUser);
        assertFalse(result);
        verify(emailService).sendHtmlEmail(eq("company@test.com"), anyString(), anyString());
    }

    @Test
    void isCustomerLicenseVerifiedShouldReturnTrueWhenApprovedLicenseExistsAndSuperAdmin() {
        Long userId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        CustomerLicense license = new CustomerLicense();
        license.setStatus(Status.APPROVED);
        when(customerLicenseRepository.findByUserid(userId)).thenReturn(license);
        boolean result = userManagementService.isCustomerLicenseVerified(userId, securityUser);
        assertTrue(result);
        verify(customerLicenseRepository).findByUserid(userId);
    }

    @Test
    void isCustomerLicenseVerifiedShouldReturnTrueWhenApprovedLicenseExistsAndMatchingUserId() {
        Long userId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        User user = new User();
        user.setUserid(userId);
        CustomerLicense license = new CustomerLicense();
        license.setStatus(Status.APPROVED);
        when(userService.findByEmail("user@test.com")).thenReturn(user);
        when(customerLicenseRepository.findByUserid(userId)).thenReturn(license);
        boolean result = userManagementService.isCustomerLicenseVerified(userId, securityUser);
        assertTrue(result);
        verify(customerLicenseRepository).findByUserid(userId);
    }

    @Test
    void isCustomerLicenseVerifiedShouldThrowValidationExceptionWhenUnauthorizedAccess() {
        Long userId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        User user = new User();
        user.setUserid(2L);
        when(userService.findByEmail("user@test.com")).thenReturn(user);
        assertThrows(ValidationException.class, () -> userManagementService.isCustomerLicenseVerified(userId, securityUser));
    }

    @Test
    void isCustomerLicenseVerifiedShouldReturnFalseAndSendEmailWhenLicenseNotFound() {
        Long userId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        User user = new User();
        user.setUserid(userId);
        when(userService.findByEmail("user@test.com")).thenReturn(user);
        when(customerLicenseRepository.findByUserid(userId)).thenReturn(null);
        boolean result = userManagementService.isCustomerLicenseVerified(userId, securityUser);
        assertFalse(result);
        verify(emailService).sendHtmlEmail(eq("user@test.com"), anyString(), anyString());
    }

    @Test
    void isCustomerLicenseVerifiedShouldReturnFalseAndSendEmailWhenLicenseNotApproved() {
        Long userId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        User user = new User();
        user.setUserid(userId);
        CustomerLicense license = new CustomerLicense();
        license.setStatus(Status.PENDING);
        when(userService.findByEmail("user@test.com")).thenReturn(user);
        when(customerLicenseRepository.findByUserid(userId)).thenReturn(license);
        boolean result = userManagementService.isCustomerLicenseVerified(userId, securityUser);
        assertFalse(result);
        verify(emailService).sendHtmlEmail(eq("user@test.com"), anyString(), anyString());
    }

    @Test
    void verifyBusinessDocumentsShouldApproveAndSendEmailWhenApproveIsTrue() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(2L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(1);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.APPROVED);
        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        doNothing().when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyBusinessDocuments(businessVerificationId, true, securityUser);
        verify(emailService).sendHtmlEmail(eq("company@test.com"), anyString(), anyString());
        verify(sqsProducer, atLeast(1)).produce(anyString(), any(Map.class));
    }

    @Test
    void verifyBusinessDocumentsShouldRejectAndSendEmailWhenApproveIsFalse() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(1);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.REJECTED);
        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        userManagementService.verifyBusinessDocuments(businessVerificationId, false, securityUser);
        verify(emailService).sendHtmlEmail(eq("company@test.com"), anyString(), anyString());
        verify(sqsProducer, never()).produce(anyString(), any(Map.class));
    }

    @Test
    void verifyBusinessDocumentsShouldSendFinalRejectionEmailWhenMaxAttemptsReached() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(3);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.REJECTED);
        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        userManagementService.verifyBusinessDocuments(businessVerificationId, false, securityUser);
        verify(emailService).sendHtmlEmail(eq("company@test.com"), anyString(), anyString());
    }

    @Test
    void verifyCustomerLicenseShouldApproveAndSendEmailWhenApproveIsTrue() {
        Long customerLicenseId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        CustomerLicense license = new CustomerLicense();
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(1L);
        savedLicense.setStatus(Status.APPROVED);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("user@test.com");
        when(customerLicenseRepository.findById(customerLicenseId)).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        when(userService.findUserById(1L)).thenReturn(Optional.of(user));
        doNothing().when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyCustomerLicense(customerLicenseId, true, securityUser);
        verify(emailService).sendHtmlEmail(eq("user@test.com"), anyString(), anyString());
        verify(sqsProducer, atLeast(1)).produce(anyString(), any(Map.class));
    }

    @Test
    void verifyCustomerLicenseShouldRejectAndSendEmailWhenApproveIsFalse() {
        Long customerLicenseId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        CustomerLicense license = new CustomerLicense();
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(1L);
        savedLicense.setStatus(Status.REJECTED);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("user@test.com");
        when(customerLicenseRepository.findById(customerLicenseId)).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        when(userService.findUserById(1L)).thenReturn(Optional.of(user));
        userManagementService.verifyCustomerLicense(customerLicenseId, false, securityUser);
        verify(emailService).sendHtmlEmail(eq("user@test.com"), anyString(), anyString());
        verify(sqsProducer, never()).produce(anyString(), any(Map.class));
    }

    @Test
    void verifyCustomerLicenseShouldPublishStatusChangeWhenRejectedFromApproved() {
        Long customerLicenseId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        CustomerLicense license = new CustomerLicense();
        license.setUserid(1L);
        license.setStatus(Status.APPROVED);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(1L);
        savedLicense.setStatus(Status.REJECTED);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("user@test.com");
        when(customerLicenseRepository.findById(customerLicenseId)).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        when(userService.findUserById(1L)).thenReturn(Optional.of(user));
        userManagementService.verifyCustomerLicense(customerLicenseId, false, securityUser);
        verify(sqsProducer, atLeast(1)).produce(anyString(), any(Map.class));
    }

    @Test
    void getVerifiedCompanyDetailsShouldReturnCompanyDetailsWhenSecurityUserHasCompanyId() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(companyId, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setName("Test Company");
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        CompanyDetailsResponseDTO result = userManagementService.getVerifiedCompanyDetails(securityUser);
        assertNotNull(result);
        assertEquals(companyId, result.companyId());
        assertEquals("Test Company", result.name());
    }

    @Test
    void getVerifiedCompanyDetailsShouldThrowExceptionWhenCompanyIdIsNull() {
        SecurityUser securityUser = new SecurityUser(null, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertThrows(ValidationException.class, () -> userManagementService.getVerifiedCompanyDetails(securityUser));
    }

    @Test
    void getVerifiedCompanyDetailsWithCompanyIdShouldReturnCompanyDetails() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(companyId, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setName("Test Company");
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        CompanyDetailsResponseDTO result = userManagementService.getVerifiedCompanyDetails(companyId, securityUser);
        assertNotNull(result);
        assertEquals(companyId, result.companyId());
        assertEquals("Test Company", result.name());
    }

    @Test
    void uploadLicenseShouldReturnCustomerLicense() {
        String licenseNumber = "DL123456";
        String countryOfIssue = "US";
        MultipartFile file = mock(MultipartFile.class);
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        User user = new User();
        user.setUserid(1L);
        CustomerLicense license = new CustomerLicense();
        license.setUserid(1L);
        when(userService.findByEmail("user@test.com")).thenReturn(user);
        when(customerLicenseService.uploadLicense(eq(1L), any(LicenseUploadRequest.class), eq(file))).thenReturn(license);
        CustomerLicense result = userManagementService.uploadLicense(licenseNumber, countryOfIssue, file, securityUser);
        assertNotNull(result);
        assertEquals(1L, result.getUserid());
        verify(customerLicenseService).uploadLicense(eq(1L), any(LicenseUploadRequest.class), eq(file));
    }

    @Test
    void getCompaniesShouldReturnPagedCompanies() {
        Pageable pageable = PageRequest.of(0, 10);
        Company company = new Company();
        company.setCompanyid(1L);
        Page<Company> companies = new PageImpl<>(List.of(company));
        when(companyService.findAll(pageable)).thenReturn(companies);
        Page<Company> result = userManagementService.getCompanies(pageable);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(companyService).findAll(pageable);
    }

    @Test
    void getCompaniesByStatusShouldReturnPagedCompaniesByStatus() {
        Status status = Status.APPROVED;
        Pageable pageable = PageRequest.of(0, 10);
        Company company = new Company();
        company.setCompanyid(1L);
        Page<Company> companies = new PageImpl<>(List.of(company));
        when(companyService.findByVerificationStatus(status, pageable)).thenReturn(companies);
        Page<Company> result = userManagementService.getCompaniesByStatus(status, pageable);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(companyService).findByVerificationStatus(status, pageable);
    }

    @Test
    void getOutletsByEmployeeEmailShouldReturnOutletsList() {
        String email = "employee@test.com";
        User user = new User();
        user.setUserid(1L);
        UserOutlet userOutlet = new UserOutlet(1L, 1L);
        Outlet outlet = new Outlet();
        outlet.setOutletid(1L);
        outlet.setName("Test Outlet");
        outlet.setBranchCode("BR001");
        outlet.setLocationName("Test Location");
        outlet.setLatitude(10.0);
        outlet.setLongitude(20.0);
        outlet.setContactPhone("123456789");
        outlet.setManagerName("Manager");
        outlet.setStatus("active");
        when(userService.findByEmail(email)).thenReturn(user);
        when(userOutletService.findByUserId(1L)).thenReturn(List.of(userOutlet));
        when(outletService.findById(1L)).thenReturn(Optional.of(outlet));
        List<CreatedOutletResponse> result = userManagementService.getOutletsByEmployeeEmail(email);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().id());
        assertEquals("Test Outlet", result.getFirst().name());
    }

    @Test
    void getCompaniesWithDetailsShouldReturnPagedCompanyDetailsResponse() {
        int page = 0;
        int size = 10;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setName("Test Company");
        Page<Company> companies = new PageImpl<>(List.of(company));
        doReturn(companies).when(userManagementService).getCompanies(any(Pageable.class));
        Page<CompanyDetailsResponseDTO> result = userManagementService.getCompaniesWithDetails(page, size, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().getFirst().companyId());
        assertEquals("Test Company", result.getContent().getFirst().name());
    }

    @Test
    void getCompaniesByStatusWithDetailsShouldReturnPagedCompanyDetailsResponse() {
        Status status = Status.APPROVED;
        int page = 0;
        int size = 10;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setName("Test Company");
        Page<Company> companies = new PageImpl<>(List.of(company));
        doReturn(companies).when(userManagementService).getCompaniesByStatus(eq(status), any(Pageable.class));
        Page<CompanyDetailsResponseDTO> result = userManagementService.getCompaniesByStatusWithDetails(status, page, size, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().getFirst().companyId());
        assertEquals("Test Company", result.getContent().getFirst().name());
    }

    @Test
    void findCompanyByIdShouldReturnCompanyWhenExists() {
        Long companyId = 1L;
        Company company = new Company();
        company.setCompanyid(companyId);
        when(companyService.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(company)));
        Page<Company> result = userManagementService.getCompanies(PageRequest.of(0, 10));
        assertNotNull(result);
        verify(companyService).findAll(any(Pageable.class));
    }

    @Test
    void findBusinessVerificationByIdShouldThrowExceptionWhenNotFound() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));

        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.empty());

        assertThrows(ValidationException.class,
                () -> userManagementService.verifyBusinessDocuments(businessVerificationId, true, securityUser));
    }

    @Test
    void findCustomerLicenseByIdShouldThrowExceptionWhenNotFound() {
        Long customerLicenseId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        when(customerLicenseRepository.findById(customerLicenseId)).thenReturn(Optional.empty());

        ValidationException exception = assertThrows(ValidationException.class,
                () -> userManagementService.verifyCustomerLicense(customerLicenseId, true, securityUser));

        assertThat(exception.getMessage(), containsString("Customer license not found"));
    }


    @Test
    void findUserByEmailShouldThrowExceptionWhenNotFound() {
        String email = "user@test.com";
        when(userService.findByEmail(email)).thenReturn(null);
        assertThrows(UserNotFoundException.class, () -> userManagementService.getOutletsByEmployeeEmail(email));
    }

    @Test
    void findOutletByIdShouldThrowExceptionWhenNotFound() {
        Long outletId = 1L;
        String email = "employee@test.com";
        User user = new User();
        user.setUserid(1L);
        UserOutlet userOutlet = new UserOutlet(1L, outletId);
        when(userService.findByEmail(email)).thenReturn(user);
        when(userOutletService.findByUserId(1L)).thenReturn(List.of(userOutlet));
        when(outletService.findById(outletId)).thenReturn(Optional.empty());
        assertThrows(ValidationException.class, () -> userManagementService.getOutletsByEmployeeEmail(email));
    }

    @Test
    void findVerifiedCompanyByIdShouldReturnCompanyWhenVerified() {
        Long companyId = 1L;
        Company company = new Company();
        company.setCompanyid(companyId);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        CompanyDetailsResponseDTO result = userManagementService.getVerifiedCompanyDetails(companyId, new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        assertNotNull(result);
        verify(companyService).findById(companyId);
        verify(businessVerificationService).findByCompanyId(companyId);
    }

    @Test
    void verifyCompanyBusinessVerificationShouldThrowExceptionWhenVerificationNotFound() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(null);

        assertThrows(ValidationException.class,
                () -> userManagementService.getVerifiedCompanyDetails(companyId, securityUser));
    }

    @Test
    void verifyCompanyBusinessVerificationShouldThrowExceptionWhenNotVerified() {
        Long companyId = 1L;
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.PENDING);
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);

        assertThrows(ValidationException.class,
                () -> userManagementService.getVerifiedCompanyDetails(companyId, securityUser));
    }

    @Test
    void publishCustomerLicenseStatusChangeShouldHandleException() {
        Long userId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        CustomerLicense license = new CustomerLicense();
        license.setUserid(userId);
        license.setStatus(Status.PENDING);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(userId);
        savedLicense.setStatus(Status.APPROVED);
        User user = new User();
        user.setUserid(userId);
        user.setEmail("user@test.com");
        when(customerLicenseRepository.findById(anyLong())).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        when(userService.findUserById(userId)).thenReturn(Optional.of(user));
        doThrow(new RuntimeException("SQS error")).when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyCustomerLicense(1L, true, securityUser);
        verify(sqsProducer, atLeast(1)).produce(anyString(), any(Map.class));
    }

    @Test
    void publishCompanyVerificationShouldHandleException() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(2L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(1);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.APPROVED);
        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        doThrow(new RuntimeException("SQS error")).when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyBusinessDocuments(businessVerificationId, true, securityUser);
        verify(sqsProducer, atLeast(1)).produce(anyString(), any(Map.class));
    }

    @Test
    void publishCustomerLicenseStatusChangeShouldPublishToSqs() {
        Long userId = 1L;
        boolean approved = true;
        CustomerLicense license = new CustomerLicense();
        license.setUserid(userId);
        license.setStatus(Status.PENDING);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(userId);
        savedLicense.setStatus(Status.APPROVED);
        User user = new User();
        user.setUserid(userId);
        user.setEmail("user@test.com");
        when(customerLicenseRepository.findById(1L)).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        when(userService.findUserById(userId)).thenReturn(Optional.of(user));
        ArgumentCaptor<Map<String, Object>> messageCaptor = ArgumentCaptor.forClass(Map.class);
        doNothing().when(sqsProducer).produce(anyString(), messageCaptor.capture());
        userManagementService.verifyCustomerLicense(1L, approved, new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN"))));
        Map<String, Object> message = messageCaptor.getValue();
        assertThat(message.get("userId"), is(userId));
        assertThat(message.get("approved"), is(approved));
    }

    @Test
    void publishCompanyVerificationShouldPublishToSqs() {
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(2L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(1);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.APPROVED);
        when(businessVerificationService.findById(1L)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        ArgumentCaptor<Map<String, Object>> messageCaptor = ArgumentCaptor.forClass(Map.class);
        doNothing().when(sqsProducer).produce(anyString(), messageCaptor.capture());
        userManagementService.verifyBusinessDocuments(1L, true, new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN"))));
        Map<String, Object> message = messageCaptor.getValue();
        assertThat(message.get("companyId"), is(1L));
        assertThat(message.get("adminId"), is(2L));
    }

    @Test
    void getOutletsByEmployeeEmailShouldReturnEmptyListWhenNoOutlets() {
        String email = "employee@test.com";
        User user = new User();
        user.setUserid(1L);
        when(userService.findByEmail(email)).thenReturn(user);
        when(userOutletService.findByUserId(1L)).thenReturn(Collections.emptyList());
        List<CreatedOutletResponse> result = userManagementService.getOutletsByEmployeeEmail(email);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void uploadLicenseShouldCreateCorrectLicenseUploadRequest() {
        String licenseNumber = "DL123456";
        String countryOfIssue = "US";
        MultipartFile file = mock(MultipartFile.class);
        SecurityUser securityUser = new SecurityUser(1L, "user@test.com", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        User user = new User();
        user.setUserid(1L);
        CustomerLicense license = new CustomerLicense();
        license.setUserid(1L);
        when(userService.findByEmail("user@test.com")).thenReturn(user);
        when(customerLicenseService.uploadLicense(eq(1L), any(LicenseUploadRequest.class), eq(file))).thenReturn(license);
        userManagementService.uploadLicense(licenseNumber, countryOfIssue, file, securityUser);
        ArgumentCaptor<LicenseUploadRequest> requestCaptor = ArgumentCaptor.forClass(LicenseUploadRequest.class);
        verify(customerLicenseService).uploadLicense(eq(1L), requestCaptor.capture(), eq(file));
        LicenseUploadRequest request = requestCaptor.getValue();
        assertEquals(licenseNumber, request.licenseNumber());
        assertEquals(countryOfIssue, request.countryOfIssue());
    }

    @Test
    void verifyBusinessDocumentsShouldUpdateStatusAndTimestamp() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(1);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.APPROVED);
        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        doNothing().when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyBusinessDocuments(businessVerificationId, true, securityUser);
        ArgumentCaptor<BusinessVerification> verificationCaptor = ArgumentCaptor.forClass(BusinessVerification.class);
        verify(businessVerificationService).save(verificationCaptor.capture());
        BusinessVerification capturedVerification = verificationCaptor.getValue();
        assertEquals(Status.APPROVED, capturedVerification.getStatus());
        assertNotNull(capturedVerification.getUpdatedAt());
    }

    @Test
    void verifyCustomerLicenseShouldUpdateStatusCorrectly() {
        Long customerLicenseId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        CustomerLicense license = new CustomerLicense();
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(1L);
        savedLicense.setStatus(Status.APPROVED);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("user@test.com");
        when(customerLicenseRepository.findById(customerLicenseId)).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        when(userService.findUserById(1L)).thenReturn(Optional.of(user));
        doNothing().when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyCustomerLicense(customerLicenseId, true, securityUser);
        ArgumentCaptor<CustomerLicense> licenseCaptor = ArgumentCaptor.forClass(CustomerLicense.class);
        verify(customerLicenseRepository).save(licenseCaptor.capture());
        CustomerLicense capturedLicense = licenseCaptor.getValue();
        assertEquals(Status.APPROVED, capturedLicense.getStatus());
    }

    @Test
    void getCompaniesWithDetailsShouldCreateCorrectPageRequest() {
        int page = 1;
        int size = 20;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setName("Test Company");
        Page<Company> companies = new PageImpl<>(List.of(company));
        doReturn(companies).when(userManagementService).getCompanies(any(Pageable.class));
        userManagementService.getCompaniesWithDetails(page, size, securityUser);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(userManagementService).getCompanies(pageableCaptor.capture());
        Pageable capturedPageable = pageableCaptor.getValue();
        assertEquals(page, capturedPageable.getPageNumber());
        assertEquals(size, capturedPageable.getPageSize());
    }

    @Test
    void getCompaniesByStatusWithDetailsShouldCreateCorrectPageRequest() {
        Status status = Status.APPROVED;
        int page = 1;
        int size = 20;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setName("Test Company");
        Page<Company> companies = new PageImpl<>(List.of(company));
        doReturn(companies).when(userManagementService).getCompaniesByStatus(eq(status), any(Pageable.class));
        userManagementService.getCompaniesByStatusWithDetails(status, page, size, securityUser);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(userManagementService).getCompaniesByStatus(eq(status), pageableCaptor.capture());
        Pageable capturedPageable = pageableCaptor.getValue();
        assertEquals(page, capturedPageable.getPageNumber());
        assertEquals(size, capturedPageable.getPageSize());
    }

    @Test
    void isBusinessAdminVerifiedShouldHandleNullAdminEmail() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(companyId, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = new Company();
        company.setAdminEmail(null);
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.REJECTED);
        verification.setCompany(company);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        boolean result = userManagementService.isBusinessAdminVerified(companyId, securityUser);
        assertFalse(result);
        verify(emailService, never()).sendHtmlEmail(anyString(), anyString(), anyString());
    }

    @Test
    void isCustomerLicenseVerifiedShouldHandleNullUserEmail() {
        Long userId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        User user = new User();
        user.setUserid(userId);
        when(userService.findByEmail(null)).thenReturn(user);
        when(customerLicenseRepository.findByUserid(userId)).thenReturn(null);
        boolean result = userManagementService.isCustomerLicenseVerified(userId, securityUser);
        assertFalse(result);
        verify(emailService, never()).sendHtmlEmail(anyString(), anyString(), anyString());
    }

    @Test
    void isBusinessAdminVerifiedShouldReturnTrueWhenApprovedAndHasNullCompanyId() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(null, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        verification.setCompany(company);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        boolean result = userManagementService.isBusinessAdminVerified(companyId, securityUser);
        assertTrue(result);
        verify(businessVerificationService).findByCompanyId(companyId);
    }

    @Test
    void verifyBusinessDocumentsShouldHandleNullAttempts() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(null);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.REJECTED);
        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        userManagementService.verifyBusinessDocuments(businessVerificationId, false, securityUser);
        verify(emailService).sendHtmlEmail(eq("company@test.com"), anyString(), anyString());
    }

    @Test
    void verifyCustomerLicenseShouldNotPublishWhenRejectedFromPending() {
        Long customerLicenseId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        CustomerLicense license = new CustomerLicense();
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(1L);
        savedLicense.setStatus(Status.REJECTED);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("user@test.com");
        when(customerLicenseRepository.findById(customerLicenseId)).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        when(userService.findUserById(1L)).thenReturn(Optional.of(user));
        userManagementService.verifyCustomerLicense(customerLicenseId, false, securityUser);
        verify(sqsProducer, never()).produce(anyString(), any(Map.class));
    }

    @Test
    void verifyBusinessDocumentsShouldUpdateDate() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(1);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.APPROVED);
        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        doNothing().when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyBusinessDocuments(businessVerificationId, true, securityUser);
        verify(businessVerificationService).save(any(BusinessVerification.class));
        assertThat(verification.getUpdatedAt(), is(notNullValue()));
    }

    @Test
    void getOutletsByEmployeeEmailShouldHandleMultipleOutlets() {
        String email = "employee@test.com";
        User user = new User();
        user.setUserid(1L);
        UserOutlet userOutlet1 = new UserOutlet(1L, 1L);
        UserOutlet userOutlet2 = new UserOutlet(1L, 2L);
        Outlet outlet1 = new Outlet();
        outlet1.setOutletid(1L);
        outlet1.setName("Outlet 1");
        outlet1.setBranchCode("BR001");
        outlet1.setLocationName("Location 1");
        outlet1.setLatitude(10.0);
        outlet1.setLongitude(20.0);
        outlet1.setContactPhone("123456789");
        outlet1.setManagerName("Manager 1");
        outlet1.setStatus("active");
        Outlet outlet2 = new Outlet();
        outlet2.setOutletid(2L);
        outlet2.setName("Outlet 2");
        outlet2.setBranchCode("BR002");
        outlet2.setLocationName("Location 2");
        outlet2.setLatitude(30.0);
        outlet2.setLongitude(40.0);
        outlet2.setContactPhone("987654321");
        outlet2.setManagerName("Manager 2");
        outlet2.setStatus("active");
        when(userService.findByEmail(email)).thenReturn(user);
        when(userOutletService.findByUserId(1L)).thenReturn(Arrays.asList(userOutlet1, userOutlet2));
        when(outletService.findById(1L)).thenReturn(Optional.of(outlet1));
        when(outletService.findById(2L)).thenReturn(Optional.of(outlet2));
        List<CreatedOutletResponse> result = userManagementService.getOutletsByEmployeeEmail(email);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals(2L, result.get(1).id());
    }

    @Test
    void verifyCompanyBusinessVerificationShouldPassWhenApproved() {
        Long companyId = 1L;
        Company company = new Company();
        company.setCompanyid(companyId);
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        CompanyDetailsResponseDTO result = userManagementService.getVerifiedCompanyDetails(companyId, new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        assertNotNull(result);
        verify(businessVerificationService).findByCompanyId(companyId);
    }

    @Test
    void constructorShouldInitializeAllFields() {
        UserManagementService service = new UserManagementService(businessVerificationService, customerLicenseRepository, companyService, outletService, emailService, licenseUploadService, userOutletService, userService, sqsProducer, customerLicenseService, profilePictureService);
        assertNotNull(service);
    }

    @Test
    void findBusinessVerificationByIdShouldReturnWhenExists() {
        Long businessVerificationId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminEmail("company@test.com");
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(company);
        verification.setAttempts(1);
        BusinessVerification savedVerification = new BusinessVerification();
        savedVerification.setCompany(company);
        savedVerification.setStatus(Status.APPROVED);
        when(businessVerificationService.findById(businessVerificationId)).thenReturn(Optional.of(verification));
        when(businessVerificationService.save(any(BusinessVerification.class))).thenReturn(savedVerification);
        doNothing().when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyBusinessDocuments(businessVerificationId, true, securityUser);
        verify(businessVerificationService).findById(businessVerificationId);
    }

    @Test
    void findCustomerLicenseByIdShouldReturnWhenExists() {
        Long customerLicenseId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN")));
        CustomerLicense license = new CustomerLicense();
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(1L);
        savedLicense.setStatus(Status.APPROVED);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("user@test.com");
        when(customerLicenseRepository.findById(customerLicenseId)).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        when(userService.findUserById(1L)).thenReturn(Optional.of(user));
        doNothing().when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyCustomerLicense(customerLicenseId, true, securityUser);
        verify(customerLicenseRepository).findById(customerLicenseId);
    }

    @Test
    void findUserByIdShouldReturnWhenExists() {
        Long userId = 1L;
        User user = new User();
        user.setUserid(userId);
        user.setEmail("user@test.com");
        when(userService.findUserById(userId)).thenReturn(Optional.of(user));
        CustomerLicense license = new CustomerLicense();
        license.setUserid(userId);
        license.setStatus(Status.PENDING);
        CustomerLicense savedLicense = new CustomerLicense();
        savedLicense.setUserid(userId);
        savedLicense.setStatus(Status.APPROVED);
        when(customerLicenseRepository.findById(anyLong())).thenReturn(Optional.of(license));
        when(customerLicenseRepository.save(any(CustomerLicense.class))).thenReturn(savedLicense);
        doNothing().when(sqsProducer).produce(anyString(), any(Map.class));
        userManagementService.verifyCustomerLicense(1L, true, new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN"))));
        verify(userService).findUserById(userId);
    }

    @Test
    void findUserByEmailShouldReturnWhenExists() {
        String email = "user@test.com";
        User user = new User();
        user.setUserid(1L);
        user.setEmail(email);
        when(userService.findByEmail(email)).thenReturn(user);
        when(userOutletService.findByUserId(1L)).thenReturn(new ArrayList<>());
        List<CreatedOutletResponse> result = userManagementService.getOutletsByEmployeeEmail(email);
        assertNotNull(result);
        verify(userService).findByEmail(email);
    }

    @Test
    void findOutletByIdShouldReturnWhenExists() {
        Long outletId = 1L;
        String email = "employee@test.com";
        User user = new User();
        user.setUserid(1L);
        UserOutlet userOutlet = new UserOutlet(1L, outletId);
        Outlet outlet = new Outlet();
        outlet.setOutletid(outletId);
        outlet.setName("Test Outlet");
        outlet.setBranchCode("BR001");
        outlet.setLocationName("Test Location");
        outlet.setLatitude(10.0);
        outlet.setLongitude(20.0);
        outlet.setContactPhone("123456789");
        outlet.setManagerName("Manager");
        outlet.setStatus("active");
        when(userService.findByEmail(email)).thenReturn(user);
        when(userOutletService.findByUserId(1L)).thenReturn(List.of(userOutlet));
        when(outletService.findById(outletId)).thenReturn(Optional.of(outlet));
        List<CreatedOutletResponse> result = userManagementService.getOutletsByEmployeeEmail(email);
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(outletService).findById(outletId);
    }

    @Test
    void findCompanyByIdShouldReturnWhenExists() {
        Long companyId = 1L;
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setName("Test Company");
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        CompanyDetailsResponseDTO result = userManagementService.getVerifiedCompanyDetails(companyId, new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        assertNotNull(result);
        assertEquals(companyId, result.companyId());
        verify(companyService).findById(companyId);
    }

    @Test
    void findCompanyByIdShouldThrowExceptionWhenNotFound() {
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(1L, "admin@test.com", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        when(companyService.findById(companyId)).thenReturn(Optional.empty());
        ValidationException exception = assertThrows(ValidationException.class, () -> userManagementService.getVerifiedCompanyDetails(companyId, securityUser));
        assertThat(exception.getMessage(), containsString("Company not found"));
    }
}
