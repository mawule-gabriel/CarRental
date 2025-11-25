package com.crs.authservice.service.registration;

import com.crs.authservice.Enum.RoleEnum;
import com.crs.authservice.entity.User;
import com.crs.authservice.event.BusinessAccountRegistrationCompleteEvent;
import com.crs.authservice.exceptions.UserAlreadyExistsException;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.request.BusinessRegistrationRequest;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessRegistrationTest {

    @Mock
    private BuildAndSaveUser buildAndSaveUser;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private S3UploadService s3UploadService;

    @InjectMocks
    private BusinessRegistration businessRegistration;

    @Captor
    private ArgumentCaptor<BusinessAccountRegistrationCompleteEvent> eventCaptor;

    private BusinessRegistrationRequest request;
    private User createdUser;
    private MockMultipartFile registrationDocFile;
    private MockMultipartFile businessLogoFile;

    @BeforeEach
    void setUp() {
        request = new BusinessRegistrationRequest("Test Business Inc.", "test@business.com",

                "02444xxx",
                "password123",
                "password123",
                "Tech",
                "ghana",
                34.9, 34.7
        );

        createdUser = new User();
        createdUser.setId(1L);
        createdUser.setEmail("test@business.com");

        registrationDocFile = new MockMultipartFile("registrationDoc", "doc.pdf", "application/pdf", "some-pdf".getBytes());
        businessLogoFile = new MockMultipartFile("businessLogo", "logo.png", "image/png", "some-image".getBytes());
    }

    @Test
    @DisplayName("Should register business, upload files, and publish event on success")
    void registerAccount_Success() throws IOException {
        String docUrl = "http://s3.com/doc.pdf";
        String logoUrl = "http://s3.com/logo.png";

        when(userRepository.findUserByEmail(anyString())).thenReturn(null);

        when(s3UploadService.uploadFileAndGetUrl(registrationDocFile)).thenReturn(docUrl);
        when(s3UploadService.uploadFileAndGetUrl(businessLogoFile)).thenReturn(logoUrl);

        when(buildAndSaveUser.build(request, userRepository, RoleEnum.BUSINESS_ADMIN.getName())).thenReturn(createdUser);
        doNothing().when(applicationEventPublisher).publishEvent(any(BusinessAccountRegistrationCompleteEvent.class));

        businessRegistration.registerAccount(request, registrationDocFile, businessLogoFile);

        verify(s3UploadService, times(1)).uploadFileAndGetUrl(registrationDocFile);
        verify(s3UploadService, times(1)).uploadFileAndGetUrl(businessLogoFile);

        verify(buildAndSaveUser, times(1)).build(request, userRepository, RoleEnum.BUSINESS_ADMIN.getName());

        verify(applicationEventPublisher, times(1)).publishEvent(eventCaptor.capture());
        BusinessAccountRegistrationCompleteEvent publishedEvent = eventCaptor.getValue();

        assertThat(publishedEvent.getUser()).isEqualTo(createdUser);
        assertThat(publishedEvent.getRequest()).isEqualTo(request);
        assertThat(publishedEvent.getRegistrationDocUrl()).isEqualTo(docUrl);
        assertThat(publishedEvent.getBusinessLogoUrl()).isEqualTo(logoUrl);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when files are missing")
    void registerAccount_ThrowsException_WhenFilesAreMissing() {
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> {
            businessRegistration.registerAccount(request, (MultipartFile[]) null);
        });
        assertThat(exception1.getMessage()).isEqualTo("Both files must be submitted");

    }

    @Test
    @DisplayName("Should throw UserAlreadyExistsException when user email already exists")
    void registerAccount_ThrowsException_WhenUserExists() throws IOException {
        when(userRepository.findUserByEmail(request.email())).thenReturn(new User());

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class, () -> {
            businessRegistration.registerAccount(request, registrationDocFile, businessLogoFile);
        });

        assertThat(exception.getMessage()).isEqualTo("user already exist,login in to continue");


        verify(s3UploadService, never()).uploadFileAndGetUrl(any());
        verify(buildAndSaveUser, never()).build(any(), any(), any());
        verify(applicationEventPublisher, never()).publishEvent(any());
    }
}
