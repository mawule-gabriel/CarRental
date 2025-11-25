package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.BusinessDocumentUploadResponse;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Timeout(10)
class BusinessDocumentServiceTest {

    @Mock
    private CompanyService companyService;

    @Mock
    private BusinessVerificationService businessVerificationService;

    @Mock
    private EmailService emailService;

    @Mock
    private LicenseUploadService documentUploadService;

    @Mock
    private UserService userService;

    @Mock
    private MultipartFile multipartFile;

    private BusinessDocumentService businessDocumentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        businessDocumentService = spy(new BusinessDocumentService(companyService, businessVerificationService, emailService, documentUploadService, userService));
    }

    @Test
    void testUploadBusinessDocumentSuccessfulUploadWithNewVerification() {
        Long companyId = 1L;
        Long adminId = 10L;
        String userEmail = "admin@test.com";
        String documentUrl = "https://s3.amazonaws.com/doc123.pdf";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = mock(Company.class);
        doReturn(companyId).when(company).getCompanyid();
        doReturn(adminId).when(company).getAdminid();
        doReturn(userEmail).when(company).getAdminEmail();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        BusinessVerification verification = mock(BusinessVerification.class);
        doReturn(Status.PENDING).when(verification).getStatus();
        doReturn(1).when(verification).getAttempts();
        doReturn(company).when(verification).getCompany();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(userEmail);
        doReturn(documentUrl).when(documentUploadService).uploadLicenseFile(adminId, multipartFile);
        doReturn(null).when(businessVerificationService).findByCompanyId(companyId);
        BusinessVerification newVerification = new BusinessVerification();
        newVerification.setCompany(company);
        newVerification.setStatus(Status.PENDING);
        newVerification.setAttempts(1);
        doReturn(newVerification).when(businessVerificationService).save(any(BusinessVerification.class));
        doReturn(company).when(companyService).save(company);
        BusinessDocumentUploadResponse result = businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser);
        assertThat(result, is(notNullValue()));
        assertThat(result.companyId(), is(equalTo(companyId)));
        assertThat(result.documentUrl(), is(equalTo(documentUrl)));
        assertThat(result.status(), is(equalTo("PENDING")));
        assertThat(result.attemptNumber(), is(equalTo(1)));
        verify(company, atLeast(1)).setBusinessRegDocumentUrl(documentUrl);
        verify(userService, atLeast(1)).findByEmail(userEmail);
        verify(documentUploadService, atLeast(1)).uploadLicenseFile(adminId, multipartFile);
        verify(companyService, atLeast(1)).save(company);
    }

    @Test
    void testUploadBusinessDocumentSuccessfulUploadWithExistingVerification() {
        Long companyId = 1L;
        Long adminId = 10L;
        String userEmail = "admin@test.com";
        String documentUrl = "https://s3.amazonaws.com/doc123.pdf";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = mock(Company.class);
        doReturn(companyId).when(company).getCompanyid();
        doReturn(adminId).when(company).getAdminid();
        doReturn(userEmail).when(company).getAdminEmail();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        BusinessVerification verification = mock(BusinessVerification.class);
        doReturn(Status.PENDING).when(verification).getStatus();
        doReturn(2).when(verification).getAttempts();
        doReturn(company).when(verification).getCompany();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(userEmail);
        doReturn(documentUrl).when(documentUploadService).uploadLicenseFile(adminId, multipartFile);
        doReturn(verification).when(businessVerificationService).findByCompanyId(companyId);
        doReturn(verification).when(businessVerificationService).save(verification);
        doReturn(company).when(companyService).save(company);
        BusinessDocumentUploadResponse result = businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser);
        assertThat(result, is(notNullValue()));
        assertThat(result.companyId(), is(equalTo(companyId)));
        assertThat(result.documentUrl(), is(equalTo(documentUrl)));
        assertThat(result.status(), is(equalTo("PENDING")));
        assertThat(result.attemptNumber(), is(equalTo(2)));
        verify(company, atLeast(1)).setBusinessRegDocumentUrl(documentUrl);
        verify(userService, atLeast(1)).findByEmail(userEmail);
        verify(documentUploadService, atLeast(1)).uploadLicenseFile(adminId, multipartFile);
        verify(companyService, atLeast(1)).save(company);
    }


    @Test
    void testValidateCompanyAndAdminSuccess() {
        Long companyId = 1L;
        Long adminId = 10L;
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = mock(Company.class);
        doReturn(adminId).when(company).getAdminid();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(userEmail);
        String documentUrl = "https://s3.amazonaws.com/doc123.pdf";
        doReturn(documentUrl).when(documentUploadService).uploadLicenseFile(adminId, multipartFile);
        doReturn(null).when(businessVerificationService).findByCompanyId(companyId);
        BusinessVerification newVerification = new BusinessVerification();
        newVerification.setCompany(company);
        newVerification.setStatus(Status.PENDING);
        newVerification.setAttempts(1);
        doReturn(newVerification).when(businessVerificationService).save(any(BusinessVerification.class));
        doReturn(company).when(companyService).save(company);
        BusinessDocumentUploadResponse result = businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser);
        assertThat(result, is(notNullValue()));
        assertThat(result.companyId(), is(equalTo(companyId)));
        assertThat(result.documentUrl(), is(equalTo(documentUrl)));
        assertThat(result.status(), is(equalTo("PENDING")));
        assertThat(result.attemptNumber(), is(equalTo(1)));
    }

    @Test
    void testValidateCompanyAndAdminUnauthorizedCompanyAccess() {
        Long companyId = 1L;
        Long differentCompanyId = 2L;
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(differentCompanyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        ValidationException exception = assertThrows(ValidationException.class, () -> businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser));
        assertThat(exception.getMessage(), is(equalTo("UNAUTHORIZED_ACCESS")));
    }

    @Test
    void testValidateCompanyAndAdminCompanyNotFound() {
        Long companyId = 1L;
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        doReturn(Optional.empty()).when(companyService).findById(companyId);
        ValidationException exception = assertThrows(ValidationException.class, () -> businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser));
        assertThat(exception.getMessage(), is(equalTo("Company not found with ID: {}" + companyId)));
    }

    @Test
    void testValidateCompanyAndAdminUnauthorizedAdminAccess() {
        Long companyId = 1L;
        Long adminId = 10L;
        Long differentAdminId = 20L;
        String userEmail = "admin@test.com";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = mock(Company.class);
        doReturn(differentAdminId).when(company).getAdminid();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(userEmail);
        ValidationException exception = assertThrows(ValidationException.class, () -> businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser));
        assertThat(exception.getMessage(), is(equalTo("UNAUTHORIZED_ACCESS")));
    }

    @Test
    void testGetOrCreateVerificationNewVerification() {
        Long companyId = 1L;
        Company company = mock(Company.class);
        doReturn(companyId).when(company).getCompanyid();
        doReturn(null).when(businessVerificationService).findByCompanyId(companyId);
        BusinessVerification savedVerification = mock(BusinessVerification.class);
        doReturn(Status.PENDING).when(savedVerification).getStatus();
        doReturn(1).when(savedVerification).getAttempts();
        doReturn(savedVerification).when(businessVerificationService).save(any(BusinessVerification.class));
        Long adminId = 10L;
        String userEmail = "admin@test.com";
        String documentUrl = "https://s3.amazonaws.com/doc123.pdf";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        doReturn(adminId).when(company).getAdminid();
        doReturn(userEmail).when(company).getAdminEmail();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(userEmail);
        doReturn(documentUrl).when(documentUploadService).uploadLicenseFile(adminId, multipartFile);
        BusinessDocumentUploadResponse result = businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser);
        assertThat(result, is(notNullValue()));
        assertThat(result.companyId(), is(equalTo(companyId)));
        assertThat(result.documentUrl(), is(equalTo(documentUrl)));
        assertThat(result.status(), is(equalTo("PENDING")));
        assertThat(result.attemptNumber(), is(equalTo(1)));
        verify(businessVerificationService, atLeast(1)).findByCompanyId(companyId);
        verify(businessVerificationService, atLeast(1)).save(any(BusinessVerification.class));
    }

    @Test
    void testGetOrCreateVerificationExistingVerificationPending() {
        Long companyId = 1L;
        Company company = mock(Company.class);
        doReturn(companyId).when(company).getCompanyid();
        BusinessVerification existingVerification = mock(BusinessVerification.class);
        doReturn(Status.PENDING).when(existingVerification).getStatus();
        doReturn(1).when(existingVerification).getAttempts();
        doReturn(company).when(existingVerification).getCompany();
        doReturn(existingVerification).when(businessVerificationService).findByCompanyId(companyId);
        doReturn(existingVerification).when(businessVerificationService).save(existingVerification);
        Long adminId = 10L;
        String userEmail = "admin@test.com";
        String documentUrl = "https://s3.amazonaws.com/doc123.pdf";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        doReturn(adminId).when(company).getAdminid();
        doReturn(userEmail).when(company).getAdminEmail();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(userEmail);
        doReturn(documentUrl).when(documentUploadService).uploadLicenseFile(adminId, multipartFile);
        doReturn(company).when(companyService).save(company);
        BusinessDocumentUploadResponse result = businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser);
        assertThat(result, is(notNullValue()));
        assertThat(result.companyId(), is(equalTo(companyId)));
        assertThat(result.documentUrl(), is(equalTo(documentUrl)));
        assertThat(result.status(), is(equalTo("PENDING")));
        assertThat(result.attemptNumber(), is(equalTo(1)));
        verify(businessVerificationService, atLeast(1)).save(existingVerification);
    }

    @Test
    void testSendEmailNotificationWithValidEmailAndPendingStatus() {
        Long companyId = 1L;
        Long adminId = 10L;
        String adminEmail = "admin@test.com";
        String documentUrl = "https://s3.amazonaws.com/doc123.pdf";
        SecurityUser securityUser = new SecurityUser(companyId, adminEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = mock(Company.class);
        doReturn(companyId).when(company).getCompanyid();
        doReturn(adminId).when(company).getAdminid();
        doReturn(adminEmail).when(company).getAdminEmail();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(adminEmail);
        doReturn(documentUrl).when(documentUploadService).uploadLicenseFile(adminId, multipartFile);
        doReturn(null).when(businessVerificationService).findByCompanyId(companyId);
        BusinessVerification newVerification = new BusinessVerification();
        newVerification.setCompany(company);
        newVerification.setStatus(Status.PENDING);
        newVerification.setAttempts(1);
        doReturn(newVerification).when(businessVerificationService).save(any(BusinessVerification.class));
        doReturn(company).when(companyService).save(company);
        businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser);
        verify(emailService, atLeast(1)).sendHtmlEmail(adminEmail, "Business Verification Status", "BUSINESS_VERIFICATION_RESUBMISSION_TEMPLATE");
    }

    @Test
    void testSendEmailNotificationWithNullEmail() {
        Long companyId = 1L;
        Long adminId = 10L;
        String userEmail = "admin@test.com";
        String documentUrl = "https://s3.amazonaws.com/doc123.pdf";
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = mock(Company.class);
        doReturn(companyId).when(company).getCompanyid();
        doReturn(adminId).when(company).getAdminid();
        doReturn(null).when(company).getAdminEmail();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(userEmail);
        doReturn(documentUrl).when(documentUploadService).uploadLicenseFile(adminId, multipartFile);
        doReturn(null).when(businessVerificationService).findByCompanyId(companyId);
        BusinessVerification newVerification = new BusinessVerification();
        newVerification.setCompany(company);
        newVerification.setStatus(Status.PENDING);
        newVerification.setAttempts(1);
        doReturn(newVerification).when(businessVerificationService).save(any(BusinessVerification.class));
        doReturn(company).when(companyService).save(company);

        businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser);

        verify(businessVerificationService).save(argThat(verification ->
                verification.getStatus() == Status.PENDING &&
                        verification.getAttempts() == 1 &&
                        verification.getCompany().equals(company)
        ));

        verify(documentUploadService).uploadLicenseFile(adminId, multipartFile);

        verify(companyService).save(company);

        verify(emailService, never()).sendEmail(any(), any(), any());
    }


    @Test
    void testSendEmailNotificationWithRejectedStatus() {
        Long companyId = 1L;
        Long adminId = 10L;
        String adminEmail = "admin@test.com";
        String documentUrl = "https://s3.amazonaws.com/doc123.pdf";
        SecurityUser securityUser = new SecurityUser(companyId, adminEmail, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Company company = mock(Company.class);
        doReturn(companyId).when(company).getCompanyid();
        doReturn(adminId).when(company).getAdminid();
        doReturn(adminEmail).when(company).getAdminEmail();
        User user = mock(User.class);
        doReturn(adminId).when(user).getUserid();
        BusinessVerification existingVerification = mock(BusinessVerification.class);
        doReturn(Status.REJECTED).when(existingVerification).getStatus();
        doReturn(1).when(existingVerification).getAttempts();
        doReturn(company).when(existingVerification).getCompany();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(user).when(userService).findByEmail(adminEmail);
        doReturn(documentUrl).when(documentUploadService).uploadLicenseFile(adminId, multipartFile);
        doReturn(existingVerification).when(businessVerificationService).findByCompanyId(companyId);
        doReturn(existingVerification).when(businessVerificationService).save(existingVerification);
        doReturn(company).when(companyService).save(company);
        businessDocumentService.uploadBusinessDocument(companyId, multipartFile, securityUser);

        verify(documentUploadService).uploadLicenseFile(adminId, multipartFile);

        verify(companyService).save(company);

        verify(emailService, never()).sendEmail(any(), any(), any());
    }
}
