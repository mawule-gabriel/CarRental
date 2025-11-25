package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.EmailVerificationDTO;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.exception.EmailSendingException;
import com.crs.usermanagementservice.repository.CompanyRepository;
import com.crs.usermanagementservice.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.crs.usermanagementservice.util.Constants.*;

@RequiredArgsConstructor
@Service
public class EmailVerificationListener {
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;

    private static final Logger LOG = LoggerFactory.getLogger(EmailVerificationListener.class);

    /**
     * Listens to the email verification queue and synchronously verifies a company admin or a regular user.
     * The process is transactional to ensure the database update and email are handled atomically.
     *
     * @param messagePayload The verification details from the SQS message.
     */
    @SqsListener(value = EMAIL_VERIFICATION_QUEUE)
    @Transactional
    public void handleEmailVerification(String messagePayload) {
        LOG.info("Starting email verification process for user");
        try {
            EmailVerificationDTO verificationDTO = objectMapper.readValue(messagePayload, EmailVerificationDTO.class);

            User user = userRepository.findByEmail(verificationDTO.email());
            if (user != null) {
                LOG.info("User found with email: {}, current verification status: {}",
                        verificationDTO.email(), user.isEmailVerified());

                user.setEmailVerified(true);
                userRepository.save(user);

                LOG.info("User email verification status updated to: {}", user.isEmailVerified());
                String template = determineEmailTemplate(user);

                emailService.sendHtmlEmail(
                        verificationDTO.email(),
                        "Email Verification Complete",
                        template
                );

                LOG.info("Email verification process completed successfully for user: {} with template: {}",
                        verificationDTO.email(), template);
            } else {
                LOG.warn("User not found for email: {}", verificationDTO.email());
            }
        } catch (Exception e) {
            throw new EmailSendingException("Failed to process email verification", e);
        }
    }

    /**
     * Determines the appropriate email template based on user type.
     *
     * @param user the user whose email is being verified
     * @return the template name to use
     */
    private String determineEmailTemplate(User user) {
        Company company = companyRepository.findByAdminid(user.getUserid());
        if (company != null) {
            LOG.info("User {} is a business admin, using business template", user.getEmail());
            return EMAIL_VERIFICATION_COMPLETE_TEMPLATE;
        } else {
            LOG.info("User {} is a customer, using customer template", user.getEmail());
            return CUSTOMER_EMAIL_VERIFICATION_COMPLETE_TEMPLATE;
        }
    }
}