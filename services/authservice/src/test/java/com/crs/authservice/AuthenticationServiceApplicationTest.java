package com.crs.authservice;

import com.crs.authservice.service.s3.S3UploadService;
import io.awspring.cloud.sqs.listener.MessageListenerContainerRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

@SpringBootTest
@ActiveProfiles("test")

@TestPropertySource(properties = {

        "app.verification-base-url=http://localhost:8080/api/v1/auth/verify",
        "app.redirect-url: https://auto-hive.site/login",
        "app.frontend-reset-url: https://auto-hive.site/password-reset/create-new",
        "app.backend-reset-endpoint: https://8n35ms7t-8080.uks1.devtunnels.ms/api/v1/auth/password-resets/token"
}

)
class AuthenticationServiceApplicationTest {


    @MockitoBean
    S3Client s3Client;
    @MockitoBean
    private SqsAsyncClient sqsAsyncClient;


    @MockitoBean
    private JavaMailSender javaMailSender;

    @MockitoBean
    S3UploadService s3UploadService;
    @MockitoBean
    private MessageListenerContainerRegistry messageListenerContainerRegistry;
    @Test
    void contextLoads() {
    }
}

