package com.crs.usermanagementservice.controller;

import com.crs.usermanagementservice.dto.BusinessDocumentUploadResponse;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.BusinessDocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Timeout(10)
class BusinessDocumentControllerTest {

    @Mock
    private BusinessDocumentService businessDocumentService;

    private BusinessDocumentController businessDocumentController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        businessDocumentController = new BusinessDocumentController(businessDocumentService);
    }

    @Test
    void testUploadBusinessDocumentWithDifferentCompanyId() {
        Long companyId = 999L;
        MultipartFile mockFile = mock(MultipartFile.class);
        SecurityUser securityUser = new SecurityUser(2L, "test@example.com", List.of(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN")));
        BusinessDocumentUploadResponse mockResponse = new BusinessDocumentUploadResponse(companyId, "https://example.com/another-document.pdf", "APPROVED", 2);
        doReturn(mockResponse).when(businessDocumentService).uploadBusinessDocument(companyId, mockFile, securityUser);
        ResponseEntity<BusinessDocumentUploadResponse> result = businessDocumentController.uploadBusinessDocument(companyId, mockFile, securityUser);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertThat(result.getBody(), is(notNullValue()));
        assertThat(result.getBody().companyId(), is(equalTo(999L)));
        assertThat(result.getBody().documentUrl(), is(equalTo("https://example.com/another-document.pdf")));
        assertThat(result.getBody().status(), is(equalTo("APPROVED")));
        assertThat(result.getBody().attemptNumber(), is(equalTo(2)));
        verify(businessDocumentService, atLeast(1)).uploadBusinessDocument(companyId, mockFile, securityUser);
    }

    @Test
    void testUploadBusinessDocumentWithNullFile() {
        Long companyId = 1L;
        MultipartFile nullFile = null;
        SecurityUser securityUser = new SecurityUser(1L, "admin@example.com", List.of(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN")));
        BusinessDocumentUploadResponse mockResponse = new BusinessDocumentUploadResponse(companyId, "https://example.com/document.pdf", "PENDING", 1);
        doReturn(mockResponse).when(businessDocumentService).uploadBusinessDocument(companyId, nullFile, securityUser);
        ResponseEntity<BusinessDocumentUploadResponse> result = businessDocumentController.uploadBusinessDocument(companyId, nullFile, securityUser);
        assertThat(result.getStatusCode(), is(equalTo(HttpStatus.CREATED)));
        assertThat(result.getBody(), is(notNullValue()));
        verify(businessDocumentService, atLeast(1)).uploadBusinessDocument(companyId, nullFile, securityUser);
    }

    @Test
    void testUploadBusinessDocumentWithZeroCompanyId() {
        Long companyId = 0L;
        MultipartFile mockFile = mock(MultipartFile.class);
        SecurityUser securityUser = new SecurityUser(1L, "admin@example.com", List.of(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN")));
        BusinessDocumentUploadResponse mockResponse = new BusinessDocumentUploadResponse(companyId, "https://example.com/document.pdf", "REJECTED", 3);
        doReturn(mockResponse).when(businessDocumentService).uploadBusinessDocument(companyId, mockFile, securityUser);
        ResponseEntity<BusinessDocumentUploadResponse> result = businessDocumentController.uploadBusinessDocument(companyId, mockFile, securityUser);
        assertThat(result.getStatusCode(), is(equalTo(HttpStatus.CREATED)));
        assertThat(result.getBody(), is(notNullValue()));
        assertThat(result.getBody().companyId(), is(equalTo(0L)));
        assertThat(result.getBody().status(), is(equalTo("REJECTED")));
        assertThat(result.getBody().attemptNumber(), is(equalTo(3)));
        verify(businessDocumentService, atLeast(1)).uploadBusinessDocument(companyId, mockFile, securityUser);
    }

    @Test
    void testUploadBusinessDocumentWithNegativeCompanyId() {
        Long companyId = -1L;
        MultipartFile mockFile = mock(MultipartFile.class);
        SecurityUser securityUser = new SecurityUser(1L, "admin@example.com", List.of(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN")));
        BusinessDocumentUploadResponse mockResponse = new BusinessDocumentUploadResponse(companyId, "https://example.com/document.pdf", "PENDING", 1);
        doReturn(mockResponse).when(businessDocumentService).uploadBusinessDocument(companyId, mockFile, securityUser);
        ResponseEntity<BusinessDocumentUploadResponse> result = businessDocumentController.uploadBusinessDocument(companyId, mockFile, securityUser);
        assertThat(result.getStatusCode(), is(equalTo(HttpStatus.CREATED)));
        assertThat(result.getBody(), is(notNullValue()));
        assertThat(result.getBody().companyId(), is(equalTo(-1L)));
        verify(businessDocumentService, atLeast(1)).uploadBusinessDocument(companyId, mockFile, securityUser);
    }

    @Test
    void testUploadBusinessDocumentWithDifferentSecurityUser() {
        Long companyId = 1L;
        MultipartFile mockFile = mock(MultipartFile.class);
        SecurityUser securityUser = new SecurityUser(5L, "different@example.com", List.of(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN")));
        BusinessDocumentUploadResponse mockResponse = new BusinessDocumentUploadResponse(companyId, "https://example.com/document.pdf", "PENDING", 1);
        doReturn(mockResponse).when(businessDocumentService).uploadBusinessDocument(companyId, mockFile, securityUser);
        ResponseEntity<BusinessDocumentUploadResponse> result = businessDocumentController.uploadBusinessDocument(companyId, mockFile, securityUser);
        assertThat(result.getStatusCode(), is(equalTo(HttpStatus.CREATED)));
        assertThat(result.getBody(), is(notNullValue()));
        verify(businessDocumentService, atLeast(1)).uploadBusinessDocument(companyId, mockFile, securityUser);
    }

    @Test
    void testUploadBusinessDocumentVerifyServiceCall() {
        Long companyId = 123L;
        MultipartFile mockFile = mock(MultipartFile.class);
        SecurityUser securityUser = new SecurityUser(1L, "admin@example.com", List.of(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN")));
        BusinessDocumentUploadResponse mockResponse = new BusinessDocumentUploadResponse(companyId, "https://example.com/document.pdf", "PENDING", 1);
        doReturn(mockResponse).when(businessDocumentService).uploadBusinessDocument(any(Long.class), any(MultipartFile.class), any(SecurityUser.class));
        businessDocumentController.uploadBusinessDocument(companyId, mockFile, securityUser);
        verify(businessDocumentService, atLeast(1)).uploadBusinessDocument(companyId, mockFile, securityUser);
    }
}
