package com.crs.authservice.listener;
import com.crs.authservice.Enum.EmailTemplate;
import com.crs.authservice.constants.StringConstants;
import com.crs.authservice.event.BusinessAccountRegistrationCompleteEvent;
import com.crs.authservice.service.email.EmailService;
import com.crs.authservice.service.producer.SqsProducer;
import com.crs.authservice.service.tokens.AccountVerificationTokenService;
import com.crs.authservice.sqsproducerpayloads.CompanyDetailsPayload;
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
public class BusinessAccountCreationCompleteListener implements ApplicationListener<BusinessAccountRegistrationCompleteEvent> {
    private final EmailService emailService;
    private final AccountVerificationTokenService verificationTokenService;
    private final SqsProducer producer;
    @Value("${app.verification-base-url}")
    private String baseUrl;

    @Override
    @Async
    public void onApplicationEvent(BusinessAccountRegistrationCompleteEvent event) {
        String confirmToken = verificationTokenService.createAndSaveVerificationToken(event.getUser());
        String verificationUrl = baseUrl + "?token=" + confirmToken;
        String recipient = event.getUser().getEmail();
        String fullName = event.getUser().getFullName();
        String subject = StringConstants.COMPLETE_REGISTRATION;
        emailService.sendEmail(recipient, subject, EmailTemplate.CONFIRM_ACCOUNT, fullName, verificationUrl);
        CompanyDetailsPayload companyDetailsPayload =
                new CompanyDetailsPayload(event.getUser().getId(),
                        event.getUser().getEmail(),
                        event.getRequest().companyName(),
                        event.getRequest().country(),
                        event.getBusinessLogoUrl(),
                        event.getRegistrationDocUrl(),
                        event.getRequest().phoneNumber(),
                        event.getRequest().longitude(),
                        event.getRequest().latitude(),
                        event.getRequest().fullName()
                );
        producer.produce("company-creation-queue", companyDetailsPayload);
    }

}
