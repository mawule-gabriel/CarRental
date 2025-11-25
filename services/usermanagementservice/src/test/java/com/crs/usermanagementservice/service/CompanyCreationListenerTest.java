package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CompanyDetailsObject;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.CompanyCreationException;
import com.crs.usermanagementservice.repository.BusinessVerificationRepository;
import com.crs.usermanagementservice.repository.CompanyRepository;
import com.crs.usermanagementservice.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;

import static com.crs.usermanagementservice.util.Constants.COMPANY_CREATION_SUBJECT;
import static com.crs.usermanagementservice.util.Constants.COMPANY_CREATION_TEMPLATE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyCreationListenerTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private BusinessVerificationRepository businessVerificationRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CompanyCreationListener companyCreationListener;

    private CompanyDetailsObject companyDetailsObject;
    private String messagePayload;

    @BeforeEach
    void setUp() {
        companyDetailsObject = new CompanyDetailsObject(
                123L,
                "user@example.com",
                "Test Company",
                "123-456-7890",
                "https://example.com/logo.png",
                "https://example.com/doc.pdf",
                "02446655",
                -74.0060,
                40.7128,
                "John Doe"
        );

        messagePayload = "{\"userid\":123,\"email\":\"user@example.com\",\"name\":\"Test Company\",\"contactInfo\":\"123-456-7890\",\"logoUrl\":\"https://example.com/logo.png\",\"businessRegDocumentUrl\":\"https://example.com/doc.pdf\",\"registrationNumber\":\"02446655\",\"latitude\":-74.0060,\"longitude\":40.7128,\"adminFullName\":\"John Doe\"}";
    }

    @Test
    void createCompany_Success() throws Exception {
        when(objectMapper.readValue(messagePayload, CompanyDetailsObject.class)).thenReturn(companyDetailsObject);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> {
            Company company = invocation.getArgument(0);
            company.setCompanyid(1L);
            return company;
        });
        when(businessVerificationRepository.save(any(BusinessVerification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        companyCreationListener.createCompany(messagePayload);

        ArgumentCaptor<Company> companyCaptor = ArgumentCaptor.forClass(Company.class);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        ArgumentCaptor<BusinessVerification> verificationCaptor = ArgumentCaptor.forClass(BusinessVerification.class);

        verify(userRepository).save(userCaptor.capture());
        verify(companyRepository).save(companyCaptor.capture());
        verify(businessVerificationRepository).save(verificationCaptor.capture());

        User capturedUser = userCaptor.getValue();
        assertEquals(companyDetailsObject.userid(), capturedUser.getUserid());
        assertEquals(companyDetailsObject.email(), capturedUser.getEmail());

        Company capturedCompany = companyCaptor.getValue();
        assertEquals(companyDetailsObject.name(), capturedCompany.getName());
        assertEquals(companyDetailsObject.contactInfo(), capturedCompany.getContactInfo());
        assertEquals(companyDetailsObject.userid(), capturedCompany.getAdminid());
        assertEquals(companyDetailsObject.email(), capturedCompany.getAdminEmail());
        assertEquals(companyDetailsObject.adminName(), capturedCompany.getAdminFullName());
        assertFalse(capturedCompany.getVerified());

        BusinessVerification capturedVerification = verificationCaptor.getValue();
        assertEquals(capturedCompany, capturedVerification.getCompany());
        assertEquals(Status.PENDING, capturedVerification.getStatus());

        verify(emailService).sendHtmlEmail(
                companyDetailsObject.email(),
                COMPANY_CREATION_SUBJECT,
                COMPANY_CREATION_TEMPLATE,
                "companyName",
                capturedCompany.getName()
        );
    }

    @Test
    void createCompany_JsonProcessingException_ThrowsCompanyCreationException() throws Exception {
        when(objectMapper.readValue(anyString(), eq(CompanyDetailsObject.class)))
                .thenThrow(new JsonProcessingException("JSON parsing error") {
                });

        CompanyCreationException exception = assertThrows(CompanyCreationException.class, () -> companyCreationListener.createCompany("invalid-json"));
        assertEquals("Failed to process company creation", exception.getMessage());

        verify(companyRepository, never()).save(any());
        verify(businessVerificationRepository, never()).save(any());
        verify(userRepository, never()).save(any());
        verify(emailService, never()).sendHtmlEmail(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void createCompany_DataAccessExceptionOnCompanySave_ThrowsCompanyCreationException() throws Exception {
        when(objectMapper.readValue(messagePayload, CompanyDetailsObject.class)).thenReturn(companyDetailsObject);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(companyRepository.save(any(Company.class))).thenThrow(new DataAccessException("DB Connection Failed") {
        });

        CompanyCreationException exception = assertThrows(CompanyCreationException.class, () -> companyCreationListener.createCompany(messagePayload));
        assertEquals("Failed to process company creation", exception.getMessage());
        assertInstanceOf(DataAccessException.class, exception.getCause());

        verify(businessVerificationRepository, never()).save(any());
        verify(emailService, never()).sendHtmlEmail(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void createCompany_ExceptionOnEmailSend_ThrowsCompanyCreationException() throws Exception {
        when(objectMapper.readValue(messagePayload, CompanyDetailsObject.class)).thenReturn(companyDetailsObject);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> {
            Company company = invocation.getArgument(0);
            company.setCompanyid(1L);
            return company;
        });
        when(businessVerificationRepository.save(any(BusinessVerification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        doThrow(new RuntimeException("Email service down")).when(emailService).sendHtmlEmail(anyString(), anyString(), anyString(), anyString(), anyString());

        CompanyCreationException exception = assertThrows(CompanyCreationException.class, () -> companyCreationListener.createCompany(messagePayload));
        assertEquals("Failed to process company creation", exception.getMessage());

        verify(companyRepository).save(any(Company.class));
        verify(businessVerificationRepository).save(any(BusinessVerification.class));
        verify(userRepository).save(any(User.class));
    }
}