package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CustomerDetailsDTO;
import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.CustomerProcessingException;
import com.crs.usermanagementservice.repository.CustomerLicenseRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerListenerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerLicenseRepository customerLicenseRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private CustomerListener customerListener;

    private CustomerDetailsDTO customerDetailsWithLicense;
    private CustomerDetailsDTO customerDetailsWithoutLicense;
    private String messagePayloadWithLicense;
    private String messagePayloadWithoutLicense;

    @BeforeEach
    void setUp() {
        customerDetailsWithLicense = new CustomerDetailsDTO(
                1L,
                "customer@example.com",
                "B1234567",
                "USA",
                "A238283",
                "Germany",
                "https://example.com/license.pdf\""
        );
        messagePayloadWithLicense = "{\"userid\":1,\"email\":\"customer@example.com\",\"licenseNumber\":\"B1234567\",\"countryOfIssue\":\"USA\",\"licenseFileUrl\":\"https://example.com/license.pdf\"}";

        customerDetailsWithoutLicense = new CustomerDetailsDTO(
                2L,
                "newuser@example.com",
                null,
                null,
                null,
                null,
                null
        );
        messagePayloadWithoutLicense = "{\"userid\":2,\"email\":\"newuser@example.com\"}";
    }

    @Test
    void createCustomer_WithLicense_Success() throws JsonProcessingException {
        when(objectMapper.readValue(messagePayloadWithLicense, CustomerDetailsDTO.class))
                .thenReturn(customerDetailsWithLicense);

        customerListener.createCustomer(messagePayloadWithLicense);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        ArgumentCaptor<CustomerLicense> licenseCaptor = ArgumentCaptor.forClass(CustomerLicense.class);

        verify(userRepository).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();
        assertEquals(customerDetailsWithLicense.userid(), capturedUser.getUserid());
        assertEquals(customerDetailsWithLicense.email(), capturedUser.getEmail());

        verify(customerLicenseRepository).save(licenseCaptor.capture());
        CustomerLicense capturedLicense = licenseCaptor.getValue();
        assertEquals(customerDetailsWithLicense.userid(), capturedLicense.getUserid());
        assertEquals(customerDetailsWithLicense.licenseNumber(), capturedLicense.getLicenseNumber());
        assertEquals(customerDetailsWithLicense.countryOfIssue(), capturedLicense.getCountryOfIssue());
        assertEquals(customerDetailsWithLicense.licenseFileUrl(), capturedLicense.getLicenseFileUrl());
        assertEquals(Status.PENDING, capturedLicense.getStatus());

        verify(emailService).sendEmail(
                eq(customerDetailsWithLicense.email()),
                eq("License Submission Confirmation"),
                anyString()
        );
    }

    @Test
    void createCustomer_WithoutLicense_SavesUserOnly() throws JsonProcessingException {
        when(objectMapper.readValue(messagePayloadWithoutLicense, CustomerDetailsDTO.class))
                .thenReturn(customerDetailsWithoutLicense);

        customerListener.createCustomer(messagePayloadWithoutLicense);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();
        assertEquals(customerDetailsWithoutLicense.userid(), capturedUser.getUserid());
        assertEquals(customerDetailsWithoutLicense.email(), capturedUser.getEmail());

        verify(customerLicenseRepository, never()).save(any());
        verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
    }

    @Test
    void createCustomer_JsonProcessingException_ThrowsCustomerProcessingException() throws JsonProcessingException {
        String invalidPayload = "this is not json";

        when(objectMapper.readValue(invalidPayload, CustomerDetailsDTO.class))
                .thenThrow(new JsonProcessingException("JSON Error") {
                });

        CustomerProcessingException ex = assertThrows(CustomerProcessingException.class, () -> customerListener.createCustomer(invalidPayload));
        assertTrue(ex.getMessage().contains("Error processing customer license data - invalid JSON format"));

        verify(userRepository, never()).save(any());
        verify(customerLicenseRepository, never()).save(any());
        verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
    }

    @Test
    void createCustomer_DataAccessExceptionOnUserSave_ThrowsException() throws JsonProcessingException {
        when(objectMapper.readValue(messagePayloadWithLicense, CustomerDetailsDTO.class))
                .thenReturn(customerDetailsWithLicense);

        doThrow(new DataAccessException("DB Connection Failed") {
        }).when(userRepository).save(any(User.class));

        CustomerProcessingException ex = assertThrows(CustomerProcessingException.class,
                () -> customerListener.createCustomer(messagePayloadWithLicense));

        assertTrue(ex.getMessage().contains("Database error occurred while processing customer license"));
        assertInstanceOf(DataAccessException.class, ex.getCause());
        assertEquals("DB Connection Failed", ex.getCause().getMessage());

        verify(customerLicenseRepository, never()).save(any());
        verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
    }

    @Test
    void createCustomer_GenericException_ThrowsCustomerProcessingException() throws JsonProcessingException {
        when(objectMapper.readValue(messagePayloadWithLicense, CustomerDetailsDTO.class))
                .thenReturn(customerDetailsWithLicense);

        doThrow(new RuntimeException("Unexpected error")).when(userRepository).save(any(User.class));

        CustomerProcessingException ex = assertThrows(CustomerProcessingException.class,
                () -> customerListener.createCustomer(messagePayloadWithLicense));

        assertTrue(ex.getMessage().contains("Unexpected error occurred while processing customer license"));
        assertInstanceOf(RuntimeException.class, ex.getCause());
        assertEquals("Unexpected error", ex.getCause().getMessage());

        verify(customerLicenseRepository, never()).save(any());
        verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
    }
}