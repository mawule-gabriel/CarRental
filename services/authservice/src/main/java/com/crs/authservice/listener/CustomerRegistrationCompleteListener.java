package com.crs.authservice.listener;

import com.crs.authservice.Enum.EmailTemplate;
import com.crs.authservice.constants.StringConstants;
import com.crs.authservice.event.CustomerAccountRegistrationCompleteEvent;
import com.crs.authservice.service.email.EmailService;
import com.crs.authservice.service.producer.SqsProducer;
import com.crs.authservice.service.tokens.AccountVerificationTokenService;
import com.crs.authservice.sqsproducerpayloads.CustomerDetailsPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.mail.MailException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component

@Retryable(retryFor = MailException.class, maxAttempts = 2, backoff = @Backoff(delay = 100))

public class CustomerRegistrationCompleteListener implements ApplicationListener<CustomerAccountRegistrationCompleteEvent> {
    private final EmailService emailService;
    private final SqsProducer producer;
    private final AccountVerificationTokenService verificationTokenService;
    @Value("${app.verification-base-url}")
    private String baseUrl;
    @Async
    @Override
    public void onApplicationEvent(CustomerAccountRegistrationCompleteEvent event) {
        String confirmToken = verificationTokenService.createAndSaveVerificationToken(event.getUser());
        String verificationUrl = baseUrl + "?token=" + confirmToken;
        String recipient = event.getUser().getEmail();
        String fullName = event.getUser().getFullName();
        String subject = StringConstants.COMPLETE_REGISTRATION;
        emailService.sendEmail(recipient, subject, EmailTemplate.CONFIRM_ACCOUNT, fullName, verificationUrl);
        String licenseFileUrl = event.getLicenseFileUrl();
        CustomerDetailsPayload detailsObject =
                new CustomerDetailsPayload(event.getUser().getId(), event.getRequest().email(),
                        event.getRequest().LicenseNumber(),
                        event.getRequest().countryOfIssue(),
                        licenseFileUrl, fullName
                );
        producer.produce("customer-queue", detailsObject);

    }
}

