package com.crs.authservice.service.registration;

import com.crs.authservice.Enum.RoleEnum;
import com.crs.authservice.entity.User;
import com.crs.authservice.event.CustomerAccountRegistrationCompleteEvent;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.request.CustomerRegistrationRequest;
import com.crs.authservice.service.Interface.Registration;
import com.crs.authservice.service.s3.S3UploadService;
import com.crs.authservice.utils.BuildAndSaveUser;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerRegistration implements Registration<CustomerRegistrationRequest> {
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final BuildAndSaveUser buildAndSaveUser;
    private final S3UploadService s3UploadService;
    private String licenseFileUrl = null;
    @Override
    @Transactional
    public void registerAccount(CustomerRegistrationRequest customerRegistrationRequest, MultipartFile... files) {
        Registration.super.validate(userRepository, customerRegistrationRequest);
        if (files != null && files.length > 0 && files[0] != null && !files[0].isEmpty()) {
            MultipartFile licenseFile = files[0];
            try {
                licenseFileUrl = s3UploadService.uploadFileAndGetUrl(licenseFile);
            } catch (IOException e) {
                log.error("Failed to upload optional license file for user: {}. Error: {}", customerRegistrationRequest.email(), e.getMessage());
            }
        }

        User user = buildAndSaveUser.build(customerRegistrationRequest, userRepository, RoleEnum.CUSTOMER.getName());

        eventPublisher.publishEvent(new CustomerAccountRegistrationCompleteEvent(user, customerRegistrationRequest, licenseFileUrl));
    }
}
