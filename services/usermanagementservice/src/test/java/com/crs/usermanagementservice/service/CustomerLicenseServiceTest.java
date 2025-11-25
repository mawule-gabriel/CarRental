package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CustomerLicenseDTO;
import com.crs.usermanagementservice.dto.LicenseUploadRequest;
import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.LicenseUploadException;
import com.crs.usermanagementservice.exception.UserNotFoundException;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.CustomerLicenseRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Timeout(10)
class CustomerLicenseServiceTest {

    @Mock
    private CustomerLicenseRepository customerLicenseRepository;

    @Mock
    private UserService userService;

    @Mock
    private EmailService emailService;

    @Mock
    private LicenseUploadService licenseUploadService;

    private CustomerLicenseService customerLicenseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        customerLicenseService = new CustomerLicenseService(customerLicenseRepository, userService, emailService, licenseUploadService);
    }

    @Test
    void testUploadLicenseUserNotFoundThrowsUserNotFoundException() {
        Long userId = 1L;
        LicenseUploadRequest uploadRequest = new LicenseUploadRequest("LICENSE123", "US", "https://example.com/license.pdf");
        MultipartFile file = mock(MultipartFile.class);
        doReturn(Optional.empty()).when(userService).findUserById(userId);
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> customerLicenseService.uploadLicense(userId, uploadRequest, file));
        assertThat(exception.getMessage(), is(equalTo("User not found with ID: " + userId)));
        verify(userService, atLeast(1)).findUserById(userId);
    }

    @Test
    void testUploadLicenseNullFileThrowsIllegalArgumentException() {
        Long userId = 1L;
        LicenseUploadRequest uploadRequest = new LicenseUploadRequest("LICENSE123", "US", "https://example.com/license.pdf");
        User user = new User();
        user.setUserid(userId);
        user.setEmail("test@example.com");
        doReturn(Optional.of(user)).when(userService).findUserById(userId);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> customerLicenseService.uploadLicense(userId, uploadRequest, null));
        assertThat(exception.getMessage(), is(equalTo("License file must be provided")));
        verify(userService, atLeast(1)).findUserById(userId);
    }

    @Test
    void testUploadLicenseEmptyFileThrowsIllegalArgumentException() {
        Long userId = 1L;
        LicenseUploadRequest uploadRequest = new LicenseUploadRequest("LICENSE123", "US", "https://example.com/license.pdf");
        MultipartFile file = mock(MultipartFile.class);
        User user = new User();
        user.setUserid(userId);
        user.setEmail("test@example.com");
        doReturn(Optional.of(user)).when(userService).findUserById(userId);
        doReturn(true).when(file).isEmpty();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> customerLicenseService.uploadLicense(userId, uploadRequest, file));
        assertThat(exception.getMessage(), is(equalTo("License file must be provided")));
        verify(userService, atLeast(1)).findUserById(userId);
        verify(file, atLeast(1)).isEmpty();
    }

    @Test
    void testUploadLicenseUploadServiceThrowsExceptionThrowsLicenseUploadException() {
        Long userId = 1L;
        LicenseUploadRequest uploadRequest = new LicenseUploadRequest("LICENSE123", "US", "https://example.com/license.pdf");
        MultipartFile file = mock(MultipartFile.class);
        User user = new User();
        user.setUserid(userId);
        user.setEmail("test@example.com");
        doReturn(Optional.of(user)).when(userService).findUserById(userId);
        doReturn(false).when(file).isEmpty();
        doThrow(new RuntimeException("Upload failed")).when(licenseUploadService).uploadLicenseFile(userId, file);
        LicenseUploadException exception = assertThrows(LicenseUploadException.class, () -> customerLicenseService.uploadLicense(userId, uploadRequest, file));
        assertThat(exception.getMessage(), is(equalTo("Failed to upload license file for user: " + userId)));
        verify(userService, atLeast(1)).findUserById(userId);
        verify(file, atLeast(1)).isEmpty();
        verify(licenseUploadService, atLeast(1)).uploadLicenseFile(userId, file);
    }

    @Test
    void testUploadLicenseExistingLicenseApprovedThrowsValidationException() {
        Long userId = 1L;
        LicenseUploadRequest uploadRequest = new LicenseUploadRequest("LICENSE123", "US", "https://example.com/license.pdf");
        MultipartFile file = mock(MultipartFile.class);
        User user = new User();
        user.setUserid(userId);
        user.setEmail("test@example.com");
        CustomerLicense existingLicense = new CustomerLicense();
        existingLicense.setUserid(userId);
        existingLicense.setStatus(Status.APPROVED);
        doReturn(Optional.of(user)).when(userService).findUserById(userId);
        doReturn(false).when(file).isEmpty();
        doReturn("https://example.com/new-license.pdf").when(licenseUploadService).uploadLicenseFile(userId, file);
        doReturn(existingLicense).when(customerLicenseRepository).findByUserid(userId);
        ValidationException exception = assertThrows(ValidationException.class, () -> customerLicenseService.uploadLicense(userId, uploadRequest, file));
        assertThat(exception.getMessage(), is(equalTo("Cannot update an already approved license")));
        verify(userService, atLeast(1)).findUserById(userId);
        verify(file, atLeast(1)).isEmpty();
        verify(licenseUploadService, atLeast(1)).uploadLicenseFile(userId, file);
        verify(customerLicenseRepository, atLeast(1)).findByUserid(userId);
    }

    @Test
    void testUploadLicenseExistingLicenseNotApprovedUpdatesLicense() {
        Long userId = 1L;
        LicenseUploadRequest uploadRequest = new LicenseUploadRequest("LICENSE123", "US", "https://example.com/license.pdf");
        MultipartFile file = mock(MultipartFile.class);
        User user = new User();
        user.setUserid(userId);
        user.setEmail("test@example.com");
        CustomerLicense existingLicense = new CustomerLicense();
        existingLicense.setUserid(userId);
        existingLicense.setStatus(Status.PENDING);
        doReturn(Optional.of(user)).when(userService).findUserById(userId);
        doReturn(false).when(file).isEmpty();
        doReturn("https://example.com/new-license.pdf").when(licenseUploadService).uploadLicenseFile(userId, file);
        doReturn(existingLicense).when(customerLicenseRepository).findByUserid(userId);
        doReturn(existingLicense).when(customerLicenseRepository).save(any(CustomerLicense.class));
        doNothing().when(emailService).sendHtmlEmail(anyString(), anyString(), anyString());
        CustomerLicense result = customerLicenseService.uploadLicense(userId, uploadRequest, file);
        assertThat(result, is(notNullValue()));
        assertThat(result.getUserid(), is(equalTo(userId)));
        assertThat(result.getStatus(), is(equalTo(Status.PENDING)));
        verify(userService, atLeast(1)).findUserById(userId);
        verify(file, atLeast(1)).isEmpty();
        verify(licenseUploadService, atLeast(1)).uploadLicenseFile(userId, file);
        verify(customerLicenseRepository, atLeast(1)).findByUserid(userId);
        verify(customerLicenseRepository, atLeast(1)).save(any(CustomerLicense.class));
        verify(emailService, atLeast(1)).sendHtmlEmail(user.getEmail(), "License Update Received", "license-update-template");
    }

    @Test
    void testUploadLicenseNoExistingLicenseCreatesNewLicense() {
        Long userId = 1L;
        LicenseUploadRequest uploadRequest = new LicenseUploadRequest("LICENSE123", "US", "https://example.com/license.pdf");
        MultipartFile file = mock(MultipartFile.class);
        User user = new User();
        user.setUserid(userId);
        user.setEmail("test@example.com");
        CustomerLicense newLicense = new CustomerLicense();
        newLicense.setUserid(userId);
        newLicense.setStatus(Status.PENDING);
        doReturn(Optional.of(user)).when(userService).findUserById(userId);
        doReturn(false).when(file).isEmpty();
        doReturn("https://example.com/new-license.pdf").when(licenseUploadService).uploadLicenseFile(userId, file);
        doReturn(null).when(customerLicenseRepository).findByUserid(userId);
        doReturn(newLicense).when(customerLicenseRepository).save(any(CustomerLicense.class));
        doNothing().when(emailService).sendHtmlEmail(anyString(), anyString(), anyString());
        CustomerLicense result = customerLicenseService.uploadLicense(userId, uploadRequest, file);
        assertThat(result, is(notNullValue()));
        assertThat(result.getUserid(), is(equalTo(userId)));
        assertThat(result.getStatus(), is(equalTo(Status.PENDING)));
        verify(userService, atLeast(1)).findUserById(userId);
        verify(file, atLeast(1)).isEmpty();
        verify(licenseUploadService, atLeast(1)).uploadLicenseFile(userId, file);
        verify(customerLicenseRepository, atLeast(1)).findByUserid(userId);
        verify(customerLicenseRepository, atLeast(1)).save(any(CustomerLicense.class));
        verify(emailService, atLeast(1)).sendHtmlEmail(user.getEmail(), "License Submission Received", "license-submission-template");
    }

    @Test
    void testGetAllLicensesWithPageable() {
        Pageable pageable = PageRequest.of(0, 10);
        CustomerLicense license = new CustomerLicense();
        license.setCustomerlicenseid(1L);
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("test@example.com");
        List<CustomerLicense> licenses = List.of(license);
        Page<CustomerLicense> licensePage = new PageImpl<>(licenses, pageable, licenses.size());
        doReturn(licensePage).when(customerLicenseRepository).findAll(pageable);
        doReturn(Optional.of(user)).when(userService).findUserById(1L);
        Page<CustomerLicenseDTO> result = customerLicenseService.getAllLicenses(pageable);
        assertThat(result, is(notNullValue()));
        assertThat(result.getContent().size(), is(equalTo(1)));
        verify(customerLicenseRepository, atLeast(1)).findAll(pageable);
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetAllLicensesWithPageableUserNotFoundThrowsUserNotFoundException() {
        Pageable pageable = PageRequest.of(0, 10);
        CustomerLicense license = new CustomerLicense();
        license.setCustomerlicenseid(1L);
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        List<CustomerLicense> licenses = List.of(license);
        Page<CustomerLicense> licensePage = new PageImpl<>(licenses, pageable, licenses.size());
        doReturn(licensePage).when(customerLicenseRepository).findAll(pageable);
        doReturn(Optional.empty()).when(userService).findUserById(1L);
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> customerLicenseService.getAllLicenses(pageable));
        assertThat(exception.getMessage(), is(equalTo("User not found for license ID: 1")));
        verify(customerLicenseRepository, atLeast(1)).findAll(pageable);
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetLicensesByStatusWithPageable() {
        Status status = Status.PENDING;
        Pageable pageable = PageRequest.of(0, 10);
        CustomerLicense license = new CustomerLicense();
        license.setCustomerlicenseid(1L);
        license.setUserid(1L);
        license.setStatus(status);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("test@example.com");
        List<CustomerLicense> licenses = List.of(license);
        Page<CustomerLicense> licensePage = new PageImpl<>(licenses, pageable, licenses.size());
        doReturn(licensePage).when(customerLicenseRepository).findByStatus(status, pageable);
        doReturn(Optional.of(user)).when(userService).findUserById(1L);
        Page<CustomerLicenseDTO> result = customerLicenseService.getLicensesByStatus(status, pageable);
        assertThat(result, is(notNullValue()));
        assertThat(result.getContent().size(), is(equalTo(1)));
        verify(customerLicenseRepository, atLeast(1)).findByStatus(status, pageable);
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetLicensesByStatusWithPageableUserNotFoundThrowsUserNotFoundException() {
        Status status = Status.PENDING;
        Pageable pageable = PageRequest.of(0, 10);
        CustomerLicense license = new CustomerLicense();
        license.setCustomerlicenseid(1L);
        license.setUserid(1L);
        license.setStatus(status);
        List<CustomerLicense> licenses = List.of(license);
        Page<CustomerLicense> licensePage = new PageImpl<>(licenses, pageable, licenses.size());
        doReturn(licensePage).when(customerLicenseRepository).findByStatus(status, pageable);
        doReturn(Optional.empty()).when(userService).findUserById(1L);
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> customerLicenseService.getLicensesByStatus(status, pageable));
        assertThat(exception.getMessage(), is(equalTo("User not found for license ID: 1")));
        verify(customerLicenseRepository, atLeast(1)).findByStatus(status, pageable);
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetAllLicensesWithPageAndSize() {
        int page = 0;
        int size = 10;
        CustomerLicense license = new CustomerLicense();
        license.setCustomerlicenseid(1L);
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("test@example.com");
        List<CustomerLicense> licenses = List.of(license);
        Page<CustomerLicense> licensePage = new PageImpl<>(licenses, PageRequest.of(page, size), licenses.size());
        doReturn(licensePage).when(customerLicenseRepository).findAll(any(Pageable.class));
        doReturn(Optional.of(user)).when(userService).findUserById(1L);
        Page<CustomerLicenseDTO> result = customerLicenseService.getAllLicenses(page, size);
        assertThat(result, is(notNullValue()));
        assertThat(result.getContent().size(), is(equalTo(1)));
        verify(customerLicenseRepository, atLeast(1)).findAll(any(Pageable.class));
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetLicensesByStatusWithPageAndSize() {
        Status status = Status.APPROVED;
        int page = 0;
        int size = 10;
        CustomerLicense license = new CustomerLicense();
        license.setCustomerlicenseid(1L);
        license.setUserid(1L);
        license.setStatus(status);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("test@example.com");
        List<CustomerLicense> licenses = List.of(license);
        Page<CustomerLicense> licensePage = new PageImpl<>(licenses, PageRequest.of(page, size), licenses.size());
        doReturn(licensePage).when(customerLicenseRepository).findByStatus(eq(status), any(Pageable.class));
        doReturn(Optional.of(user)).when(userService).findUserById(1L);
        Page<CustomerLicenseDTO> result = customerLicenseService.getLicensesByStatus(status, page, size);
        assertThat(result, is(notNullValue()));
        assertThat(result.getContent().size(), is(equalTo(1)));
        verify(customerLicenseRepository, atLeast(1)).findByStatus(eq(status), any(Pageable.class));
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetAllLicensesWithPageableAndSecurityUser() {
        Pageable pageable = PageRequest.of(0, 10);
        SecurityUser securityUser = new SecurityUser(1L, "admin@example.com", new ArrayList<>());
        CustomerLicense license = new CustomerLicense();
        license.setCustomerlicenseid(1L);
        license.setUserid(1L);
        license.setStatus(Status.PENDING);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("test@example.com");
        List<CustomerLicense> licenses = List.of(license);
        Page<CustomerLicense> licensePage = new PageImpl<>(licenses, pageable, licenses.size());
        doReturn(licensePage).when(customerLicenseRepository).findAll(pageable);
        doReturn(Optional.of(user)).when(userService).findUserById(1L);
        Page<CustomerLicenseDTO> result = customerLicenseService.getAllLicenses(pageable, securityUser);
        assertThat(result, is(notNullValue()));
        assertThat(result.getContent().size(), is(equalTo(1)));
        verify(customerLicenseRepository, atLeast(1)).findAll(pageable);
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetLicensesByStatusWithPageableAndSecurityUser() {
        Status status = Status.REJECTED;
        Pageable pageable = PageRequest.of(0, 10);
        SecurityUser securityUser = new SecurityUser(1L, "admin@example.com", new ArrayList<>());
        CustomerLicense license = new CustomerLicense();
        license.setCustomerlicenseid(1L);
        license.setUserid(1L);
        license.setStatus(status);
        User user = new User();
        user.setUserid(1L);
        user.setEmail("test@example.com");
        List<CustomerLicense> licenses = List.of(license);
        Page<CustomerLicense> licensePage = new PageImpl<>(licenses, pageable, licenses.size());
        doReturn(licensePage).when(customerLicenseRepository).findByStatus(status, pageable);
        doReturn(Optional.of(user)).when(userService).findUserById(1L);
        Page<CustomerLicenseDTO> result = customerLicenseService.getLicensesByStatus(status, pageable, securityUser);
        assertThat(result, is(notNullValue()));
        assertThat(result.getContent().size(), is(equalTo(1)));
        verify(customerLicenseRepository, atLeast(1)).findByStatus(status, pageable);
        verify(userService, atLeast(1)).findUserById(1L);
    }
}
