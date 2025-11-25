package com.crs.authservice.listener;

import com.crs.authservice.Enum.EmailTemplate;
import com.crs.authservice.constants.StringConstants;
import com.crs.authservice.event.EmployeeAccountRegistrationCompleteEvent;
import com.crs.authservice.service.email.EmailService;
import com.crs.authservice.service.producer.SqsProducer;
import com.crs.authservice.sqsproducerpayloads.EmployeeDetailsPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class EmployeeAccountRegistrationListener implements ApplicationListener<EmployeeAccountRegistrationCompleteEvent> {
    private final EmailService emailService;
    private final SqsProducer producer;

    @Override
    public void onApplicationEvent(EmployeeAccountRegistrationCompleteEvent event) {
        String tempPassword = event.getPassword();
        String fullName = event.getUser().getFullName();
        String email = event.getUser().getEmail();
        String subject = StringConstants.COMPLETE_REGISTRATION;
        emailService.sendEmail(email, subject, EmailTemplate.EMPLOYEE, fullName, tempPassword);

        EmployeeDetailsPayload detailsObject =
                new EmployeeDetailsPayload(
                        event.getUser().getId(),
                        event.getUser().getEmail(),
                        event.getRequest().outletId(),
                        event.getUser().getFullName(),
                        event.getRequest().phoneNumber(),
                        event.getUser().getRole().getName()
                );

        producer.produce("employee-invite-queue", detailsObject);


    }
}


