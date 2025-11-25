package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CompanyDetailsObject;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.CompanyCreationException;
import com.crs.usermanagementservice.repository.BusinessVerificationRepository;
import com.crs.usermanagementservice.repository.CompanyRepository;
import com.crs.usermanagementservice.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import static com.crs.usermanagementservice.util.Constants.*;

@RequiredArgsConstructor
@Service
@Slf4j
public class CompanyCreationListener {
    private final CompanyRepository companyRepository;
    private final BusinessVerificationRepository businessVerificationRepository;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;

    @SqsListener(value = COMPANY_CREATION_QUEUE)
    @Transactional
    public void createCompany(String messagePayload) {

        try {
            CompanyDetailsObject userDetails = objectMapper.readValue(messagePayload, CompanyDetailsObject.class);
            log.info("Processing company creation for: {}", userDetails);

            Company savedCompany = createCompanyEntity(userDetails);
            createBusinessVerification(savedCompany);
            sendConfirmationEmail(userDetails, savedCompany);
            log.info("Successfully processed company creation for: {}", userDetails.name());
            log.info("Email saved is {}", savedCompany.getAdminEmail());
        } catch (Exception e) {

            log.error("Error processing company creation for user: {}", e.getMessage(), e);

            throw new CompanyCreationException("Failed to process company creation", e);
        }
    }

    /**
     * Creates and saves a new Company entity based on the provided user details.
     *
     * @param userDetails The details of the user creating the company.
     * @return The saved Company entity.
     */
    private Company createCompanyEntity(CompanyDetailsObject userDetails) {
        Company company = new Company();
        company.setName(userDetails.name());
        company.setLatitude(userDetails.latitude());
        company.setLongitude(userDetails.longitude());
        company.setContactInfo(userDetails.contactInfo());
        company.setBusinessRegDocumentUrl(userDetails.businessRegDocumentUrl());
        company.setLogoUrl(userDetails.logoUrl());
        company.setVerified(false);
        company.setAdminid(userDetails.userid());
        company.setAdminEmail(userDetails.email());
        company.setAdminFullName(userDetails.adminName());


        saveCompanyOwnerAsaUser(userDetails.email(), userDetails.userid());
        return companyRepository.save(company);

    }

    /**
     * Creates a business verification record for the newly created company.
     *
     * @param savedCompany The company that has been saved to the database.
     */
    private void createBusinessVerification(Company savedCompany) {
        BusinessVerification verification = new BusinessVerification();
        verification.setCompany(savedCompany);
        log.debug("Status before save");
        verification.setStatus(Status.PENDING);
        verification.setCreatedAt(new Date());

        businessVerificationRepository.save(verification);
    }

    /**
     * Sends a confirmation email to the user.
     *
     * @param userDetails  The details of the user to email.
     * @param savedCompany The company that was created.
     */
    private void sendConfirmationEmail(CompanyDetailsObject userDetails, Company savedCompany) {
        emailService.sendHtmlEmail(userDetails.email(), COMPANY_CREATION_SUBJECT, COMPANY_CREATION_TEMPLATE, "companyName", savedCompany.getName());
    }

    private void saveCompanyOwnerAsaUser(String email, Long userId) {

        User user = new User();
        user.setUserid(userId);
        user.setEmail(email);
        userRepository.save(user);
    }
}