package com.crs.authservice.service.registration;

import com.crs.authservice.Enum.RoleEnum;
import com.crs.authservice.entity.User;
import com.crs.authservice.event.BusinessAccountRegistrationCompleteEvent;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.request.BusinessRegistrationRequest;
import com.crs.authservice.service.Interface.Registration;
import com.crs.authservice.service.s3.S3UploadService;
import com.crs.authservice.utils.BuildAndSaveUser;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


@Component
@RequiredArgsConstructor
public class BusinessRegistration implements Registration<BusinessRegistrationRequest> {
    private final BuildAndSaveUser buildAndSaveUser;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final S3UploadService s3UploadService;

    @Transactional
    @Override
    public void registerAccount(BusinessRegistrationRequest businessRegistrationRequest, MultipartFile... files) {

        Registration.super.validate(userRepository, businessRegistrationRequest);

        Map<String, String> uploadedUrls = uploadFilesAndGetUrls(files);
        String registrationDocumentUrl = uploadedUrls.get("registrationDocUrl");
        String businessLogoUrl = uploadedUrls.get("businessLogoUrl");
        User user = buildAndSaveUser.build(businessRegistrationRequest, userRepository, RoleEnum.BUSINESS_ADMIN.getName());

        applicationEventPublisher.publishEvent(new BusinessAccountRegistrationCompleteEvent(user, businessRegistrationRequest, registrationDocumentUrl, businessLogoUrl));

    }


    @SneakyThrows
    private Map<String, String> uploadFilesAndGetUrls(MultipartFile... files) {

        if (files == null || files.length < 2) {
            throw new IllegalArgumentException("Both files must be submitted");
        }

        Map<String, String> urls = new HashMap<>();
        MultipartFile registrationDoc = files[0];
        MultipartFile businessLogo = files[1];

        try {
            if (registrationDoc != null && !registrationDoc.isEmpty()) {
                String registrationDocUrl = s3UploadService.uploadFileAndGetUrl(registrationDoc);
                urls.put("registrationDocUrl", registrationDocUrl);
            }

            if (businessLogo != null && !businessLogo.isEmpty()) {
                String businessLogoUrl = s3UploadService.uploadFileAndGetUrl(businessLogo);
                urls.put("businessLogoUrl", businessLogoUrl);
            }

        } catch (IOException e) {
            throw new FileUploadException(" failed to upload files" + e.getMessage());

        }

        return urls;

    }


}
