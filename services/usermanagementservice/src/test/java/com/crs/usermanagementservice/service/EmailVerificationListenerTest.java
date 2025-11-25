package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.EmailVerificationDTO;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.repository.CompanyRepository;
import com.crs.usermanagementservice.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailVerificationListenerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private EmailVerificationListener emailVerificationListener;

    private EmailVerificationDTO verificationDTO;
    private String messagePayload;
    private User testUser;

    @BeforeEach
    void setUp() {
        verificationDTO = new EmailVerificationDTO(1L, "test@example.com");
        messagePayload = "{\"email\":\"test@example.com\"}";

        testUser = new User();
        testUser.setUserid(1L);
        testUser.setEmail("test@example.com");
        testUser.setEmailVerified(false);
    }

    @Test
    void handleEmailVerification_UserExists_VerifiesUserAndSendsEmail() throws JsonProcessingException {
        when(objectMapper.readValue(messagePayload, EmailVerificationDTO.class)).thenReturn(verificationDTO);
        when(userRepository.findByEmail(verificationDTO.email())).thenReturn(testUser);
        when(companyRepository.findByAdminid(testUser.getUserid())).thenReturn(null);

        emailVerificationListener.handleEmailVerification(messagePayload);

        verify(userRepository).findByEmail(verificationDTO.email());
        verify(companyRepository).findByAdminid(testUser.getUserid());

        assertTrue(testUser.isEmailVerified());

        verify(emailService).sendHtmlEmail(
                verificationDTO.email(),
                "Email Verification Complete",
                "CUSTOMER_EMAIL_VERIFICATION_COMPLETE"
        );
    }

    @Test
    void handleEmailVerification_BusinessAdmin_SendsBusinessTemplate() throws JsonProcessingException {
        Company company = new Company();
        company.setCompanyid(1L);
        company.setAdminid(testUser.getUserid());

        when(objectMapper.readValue(messagePayload, EmailVerificationDTO.class)).thenReturn(verificationDTO);
        when(userRepository.findByEmail(verificationDTO.email())).thenReturn(testUser);
        when(companyRepository.findByAdminid(testUser.getUserid())).thenReturn(company);
        emailVerificationListener.handleEmailVerification(messagePayload);

        verify(userRepository).findByEmail(verificationDTO.email());
        verify(companyRepository).findByAdminid(testUser.getUserid());

        assertTrue(testUser.isEmailVerified());

        verify(emailService).sendHtmlEmail(
                verificationDTO.email(),
                "Email Verification Complete",
                "EMAIL_VERIFICATION_COMPLETE"
        );
    }

    @Test
    void handleEmailVerification_UserNotFound_DoesNothing() throws JsonProcessingException {
        when(objectMapper.readValue(messagePayload, EmailVerificationDTO.class)).thenReturn(verificationDTO);
        when(userRepository.findByEmail(verificationDTO.email())).thenReturn(null);

        emailVerificationListener.handleEmailVerification(messagePayload);

        verify(userRepository).findByEmail(verificationDTO.email());
        verify(companyRepository, never()).findByAdminid(anyLong());
        verify(emailService, never()).sendHtmlEmail(anyString(), anyString(), anyString());
    }

    @Test
    void handleEmailVerification_InvalidJson_CatchesExceptionAndDoesNothing() throws JsonProcessingException {
        String invalidPayload = "not-a-valid-json";
        when(objectMapper.readValue(invalidPayload, EmailVerificationDTO.class))
                .thenThrow(new JsonProcessingException("JSON parsing error") {
                });

        assertThrows(RuntimeException.class, () ->
                emailVerificationListener.handleEmailVerification(invalidPayload));

        verify(userRepository, never()).findByEmail(anyString());
        verify(companyRepository, never()).findByAdminid(anyLong());
        verify(emailService, never()).sendHtmlEmail(anyString(), anyString(), anyString());
    }
}
