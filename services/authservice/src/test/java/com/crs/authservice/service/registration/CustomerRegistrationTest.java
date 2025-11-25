package com.crs.authservice.service.registration;

import com.crs.authservice.Enum.RoleEnum;
import com.crs.authservice.entity.User;
import com.crs.authservice.event.CustomerAccountRegistrationCompleteEvent;
import com.crs.authservice.exceptions.UserAlreadyExistsException;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.request.CustomerRegistrationRequest;
import com.crs.authservice.service.s3.S3UploadService;
import com.crs.authservice.utils.BuildAndSaveUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerRegistrationTest {

    @Mock
    private BuildAndSaveUser buildAndSaveUser;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private S3UploadService s3UploadService;

    @InjectMocks
    private CustomerRegistration customerRegistration;

    @Captor
    private ArgumentCaptor<CustomerAccountRegistrationCompleteEvent> eventCaptor;

    private CustomerRegistrationRequest request;
    private User createdUser;

    @BeforeEach
    void setUp() {
        request = new CustomerRegistrationRequest(
                "John Doe", "john.doe@example.com", "password123", "password123",
                "1234567890", "DL123", "USA"
        );

        createdUser = new User();
        createdUser.setId(1L);
        createdUser.setEmail("john.doe@example.com");
    }

    @Test
    @DisplayName("Should register customer WITH license file and publish event")
    void registerAccount_WithLicenseFile_Success() throws IOException {
        MockMultipartFile licenseFile = new MockMultipartFile("license", "license.jpg", "image/jpeg", "some-image".getBytes());
        String expectedUrl = "http://s3.com/license.jpg";

        when(userRepository.findUserByEmail(anyString())).thenReturn(null);
        when(s3UploadService.uploadFileAndGetUrl(licenseFile)).thenReturn(expectedUrl);
        when(buildAndSaveUser.build(request, userRepository, RoleEnum.CUSTOMER.getName())).thenReturn(createdUser);
        doNothing().when(eventPublisher).publishEvent(any(CustomerAccountRegistrationCompleteEvent.class));

        customerRegistration.registerAccount(request, licenseFile);

        verify(s3UploadService, times(1)).uploadFileAndGetUrl(licenseFile);
        verify(buildAndSaveUser, times(1)).build(any(), any(), any());
        verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());

        CustomerAccountRegistrationCompleteEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.getUser()).isEqualTo(createdUser);
        assertThat(publishedEvent.getLicenseFileUrl()).isEqualTo(expectedUrl);
    }

    @Test
    @DisplayName("Should register customer WITHOUT license file and publish event")
    void registerAccount_WithoutLicenseFile_Success() throws IOException {

        when(userRepository.findUserByEmail(anyString())).thenReturn(null);
        when(buildAndSaveUser.build(request, userRepository, RoleEnum.CUSTOMER.getName())).thenReturn(createdUser);
        doNothing().when(eventPublisher).publishEvent(any(CustomerAccountRegistrationCompleteEvent.class));


        customerRegistration.registerAccount(request);

        verify(s3UploadService, never()).uploadFileAndGetUrl(any());
        verify(buildAndSaveUser, times(1)).build(any(), any(), any());
        verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());

        CustomerAccountRegistrationCompleteEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.getUser()).isEqualTo(createdUser);
        assertThat(publishedEvent.getLicenseFileUrl()).isNull();
    }

    @Test
    @DisplayName("Should throw exception when user already exists")
    void registerAccount_Fails_WhenUserExists() throws IOException {

        when(userRepository.findUserByEmail(request.email())).thenReturn(new User());


        assertThrows(UserAlreadyExistsException.class, () -> {
            customerRegistration.registerAccount(request);
        });

        verify(s3UploadService, never()).uploadFileAndGetUrl(any());
        verify(buildAndSaveUser, never()).build(any(), any(), any());
        verify(eventPublisher, never()).publishEvent(any());
    }
}
