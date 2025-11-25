package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.EmployeeDetailsDTO;
import com.crs.usermanagementservice.dto.EmployeeOutletAssociationDTO;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.entity.UserOutlet;
import com.crs.usermanagementservice.exception.EmployeeProcessingException;
import com.crs.usermanagementservice.repository.UserOutletRepository;
import com.crs.usermanagementservice.repository.UserRepository;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.crs.usermanagementservice.util.Constants.EMPLOYEE_INVITE_QUEUE;
import static com.crs.usermanagementservice.util.Constants.EMPLOYEE_OUTLET_AUTH_QUEUE;

@Service
public class EmployeeInviteListener {

    private final UserOutletRepository userOutletRepository;
    private final SqsProducer sqsProducer;
    private static final Logger LOG = LoggerFactory.getLogger(EmployeeInviteListener.class);
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;

    public EmployeeInviteListener(UserOutletRepository userOutletRepository,
                                  SqsProducer sqsProducer,
                                  ObjectMapper objectMapper,
                                  UserRepository userRepository) {
        this.userOutletRepository = userOutletRepository;
        this.sqsProducer = sqsProducer;
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
    }

    /**
     * Listens to the employee invite queue and synchronously associates a user with an outlet.
     *
     * @param payload The details containing the user ID and outlet ID.
     */
    @SqsListener(value = EMPLOYEE_INVITE_QUEUE)
    @Transactional
    public void associateEmployee(String payload) {
        try {
            EmployeeDetailsDTO employeeDetails = objectMapper.readValue(payload, EmployeeDetailsDTO.class);
            LOG.info("Associating user {} with outlet {} and role {}", 
                    employeeDetails.userId(), employeeDetails.outletId(), employeeDetails.role());

            User user = new User();
            user.setUserid(employeeDetails.userId());
            user.setEmail(employeeDetails.email());
            user.setFullName(employeeDetails.fullName());
            user.setRole(employeeDetails.role());
            user.setPhoneNumber(employeeDetails.phoneNumber());
            user.setEmailVerified(true);
            userRepository.save(user);

            UserOutlet userOutlet = new UserOutlet(employeeDetails.userId(), employeeDetails.outletId());
            userOutletRepository.save(userOutlet);

            LOG.info("Successfully associated user {} with outlet {}", employeeDetails.userId(), employeeDetails.outletId());

            publishEmployeeOutletAssociation(employeeDetails.userId(), employeeDetails.outletId());
        } catch (Exception e) {
            throw new EmployeeProcessingException("Failed to associate user", e);
        }
    }

    /**
     * Publishes employee-outlet association to the Auth Service.
     *
     * @param userId   The ID of the employee.
     * @param outletId The ID of the outlet.
     */
    private void publishEmployeeOutletAssociation(Long userId, Long outletId) {
        try {
            EmployeeOutletAssociationDTO associationDTO = new EmployeeOutletAssociationDTO(userId, outletId);
            LOG.info("Publishing employee-outlet association for user {} and outlet {} to Auth Service", userId, outletId);

            sqsProducer.produce(EMPLOYEE_OUTLET_AUTH_QUEUE, associationDTO);
            LOG.info("Published employee-outlet association for user {} and outlet {} to Auth Service", userId, outletId);
        } catch (Exception e) {
            throw new EmployeeProcessingException("Failed to publish employee-outlet association to Auth Service", e);
        }
    }
}
