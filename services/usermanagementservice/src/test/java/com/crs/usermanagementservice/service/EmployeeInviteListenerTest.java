package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.EmployeeDetailsDTO;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.entity.UserOutlet;
import com.crs.usermanagementservice.exception.EmployeeProcessingException;
import com.crs.usermanagementservice.repository.UserOutletRepository;
import com.crs.usermanagementservice.repository.UserRepository;
import com.crs.usermanagementservice.service.producer.SqsProducer;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeInviteListenerTest {

    @Mock
    private UserOutletRepository userOutletRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SqsProducer sqsProducer;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private EmployeeInviteListener employeeInviteListener;

    private EmployeeDetailsDTO employeeDetails;
    private String payload;

    @BeforeEach
    void setUp() {
        employeeDetails = new EmployeeDetailsDTO(1L, "mawule@gmail.com", 2L, "Mawule K", "Employee", "+233123456789");
        payload = "{\"userId\":1,\"email\":\"mawule@gmail.com\",\"outletId\":2,\"fullName\":\"Mawule K\",\"role\":\"Employee\",\"phoneNumber\":\"+233123456789\"}";
    }

    @Test
    void associateEmployee_Success() throws JsonProcessingException {
        when(objectMapper.readValue(payload, EmployeeDetailsDTO.class)).thenReturn(employeeDetails);

        employeeInviteListener.associateEmployee(payload);

        verify(objectMapper).readValue(payload, EmployeeDetailsDTO.class);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        
        User capturedUser = userCaptor.getValue();
        assertEquals(employeeDetails.userId(), capturedUser.getUserid());
        assertEquals(employeeDetails.email(), capturedUser.getEmail());
        assertEquals(employeeDetails.fullName(), capturedUser.getFullName());
        assertEquals(employeeDetails.role(), capturedUser.getRole());
        assertEquals(employeeDetails.phoneNumber(), capturedUser.getPhoneNumber());
        assertTrue(capturedUser.isEmailVerified());

        ArgumentCaptor<UserOutlet> userOutletCaptor = ArgumentCaptor.forClass(UserOutlet.class);
        verify(userOutletRepository).save(userOutletCaptor.capture());

        UserOutlet capturedUserOutlet = userOutletCaptor.getValue();
        assertEquals(employeeDetails.userId(), capturedUserOutlet.getUserid());
        assertEquals(employeeDetails.outletId(), capturedUserOutlet.getOutletid());

        verify(sqsProducer).produce(anyString(), any());
    }

    @Test
    void associateEmployee_DataAccessException_ThrowsEmployeeProcessingException() throws JsonProcessingException {
        when(objectMapper.readValue(payload, EmployeeDetailsDTO.class)).thenReturn(employeeDetails);

        doThrow(new DataAccessException("DB Connection Failed") {
        }).when(userOutletRepository).save(any(UserOutlet.class));

        EmployeeProcessingException ex = assertThrows(EmployeeProcessingException.class,
                () -> employeeInviteListener.associateEmployee(payload));

        assertTrue(ex.getMessage().contains("Failed to associate user"));

        verify(userOutletRepository).save(any(UserOutlet.class));
    }

    @Test
    void associateEmployee_JsonParsingException_ThrowsEmployeeProcessingException() throws JsonProcessingException {
        String invalidPayload = "invalid json";
        when(objectMapper.readValue(invalidPayload, EmployeeDetailsDTO.class))
                .thenThrow(new RuntimeException("JSON parsing failed"));

        EmployeeProcessingException ex = assertThrows(EmployeeProcessingException.class,
                () -> employeeInviteListener.associateEmployee(invalidPayload));

        assertTrue(ex.getMessage().contains("Failed to associate user"));
    }
}
