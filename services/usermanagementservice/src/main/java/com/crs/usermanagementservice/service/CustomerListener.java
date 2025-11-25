package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CustomerDetailsDTO;
import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.CustomerProcessingException;
import com.crs.usermanagementservice.repository.CustomerLicenseRepository;
import com.crs.usermanagementservice.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.crs.usermanagementservice.util.Constants.CUSTOMER_QUEUE;

@RequiredArgsConstructor
@Service
public class CustomerListener {

    private final UserRepository userRepository;
    private final CustomerLicenseRepository customerLicenseRepository;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;

    private static final Logger LOG = LoggerFactory.getLogger(CustomerListener.class);

    /**
     * Listens to the customer queue and handles the creation of user and customer license records.
     * The process is synchronous and transactional to ensure data consistency.
     *
     * @param messagePayload The customer details received from the SQS message.
     */
    @SqsListener(value = CUSTOMER_QUEUE)
    @Transactional
    public void createCustomer(String messagePayload) {

        try {
            CustomerDetailsDTO detailsDTO = objectMapper.readValue(messagePayload, CustomerDetailsDTO.class);
            LOG.info("Processing customer details for user ID: {}", detailsDTO.userid());

            User user = new User();
            user.setUserid(detailsDTO.userid());
            user.setEmail(detailsDTO.email());
            user.setFullName(detailsDTO.fullName());
            user.setPhoneNumber(detailsDTO.phoneNumber());
            userRepository.save(user);
            LOG.info("User record saved successfully for user ID: {}", detailsDTO.userid());

            boolean licenseSubmitted = ensureAllNotNull(detailsDTO.countryOfIssue(), detailsDTO.licenseFileUrl(), detailsDTO.licenseNumber());

            if (licenseSubmitted) {
                CustomerLicense license = new CustomerLicense();
                license.setUserid(detailsDTO.userid());
                license.setLicenseNumber(detailsDTO.licenseNumber());
                license.setCountryOfIssue(detailsDTO.countryOfIssue());
                license.setLicenseFileUrl(detailsDTO.licenseFileUrl());
                license.setStatus(Status.PENDING);
                customerLicenseRepository.save(license);

                LOG.info("Customer license submitted for user ID: {}", detailsDTO.userid());
                sendLicenseConfirmationEmail(detailsDTO.email());
                LOG.info("License submission confirmation email sent to: {}", detailsDTO.email());
            }

        } catch (JsonProcessingException e) {
            String errorMessage = String.format("Error processing customer license data - invalid JSON format in message payload. Error: %s", e.getMessage());
            throw new CustomerProcessingException(errorMessage, e);
        } catch (DataAccessException e) {
            String errorMessage = String.format("Database error occurred while processing customer license for message payload. Error: %s", e.getMessage());
            throw new CustomerProcessingException(errorMessage, e);
        } catch (Exception e) {
            String errorMessage = String.format("Unexpected error occurred while processing customer license for message payload. Error: %s", e.getMessage());
            throw new CustomerProcessingException(errorMessage, e);
        }
    }

    /**
     * Sends a confirmation email for the submitted license.
     *
     * @param email The recipient's email address.
     */
    private void sendLicenseConfirmationEmail(String email) {
        emailService.sendEmail(email, "License Submission Confirmation", "Your license has been submitted for verification. We will notify you once the verification is complete.");
    }

    private boolean ensureAllNotNull(String firstparam, String secondparam, String thirdparam) {
        return firstparam != null && secondparam != null && thirdparam != null;
    }
}