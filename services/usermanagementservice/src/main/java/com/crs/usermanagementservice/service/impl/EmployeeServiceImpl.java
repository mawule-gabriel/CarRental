package com.crs.usermanagementservice.service.impl;

import com.crs.usermanagementservice.dto.EmployeeDeletionNotificationDTO;
import com.crs.usermanagementservice.dto.EmployeeDetailsDTO;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.Outlet;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.entity.UserOutlet;
import com.crs.usermanagementservice.exception.UserNotFoundException;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.*;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import com.crs.usermanagementservice.util.Constants;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service implementation for managing employee-related operations.
 * <p>
 * Provides functionality to retrieve employees by company, support pagination,
 * and remove employees from a company with appropriate authorization checks.
 * Also handles sending notification emails upon employee removal.
 */
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final OutletService outletService;
    private final UserOutletService userOutletService;
    private final UserService userService;
    private final CompanyService companyService;
    private final EmailService emailService;
    private final SqsProducer sqsProducer;
    private static final Logger LOG = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    /**
     * Gets employees by company
     *
     * @param companyId Company ID
     * @return List of employee details
     */
    @Override
    public List<EmployeeDetailsDTO> getEmployeesByCompany(Long companyId) {
        List<Long> outletIds = getOutletIdsByCompany(companyId);
        List<UserOutlet> userOutlets = userOutletService.findByOutletIds(outletIds);

        Set<Long> userIds = userOutlets.stream()
                .map(UserOutlet::getUserid)
                .collect(Collectors.toSet());

        return userIds.stream()
                .map(this::getEmployeeDetails)
                .distinct()
                .toList();
    }


    /**
     * Gets employees by company with pagination
     *
     * @param companyId Company ID
     * @param pageable  Pagination information
     * @return Page of employee details
     */
    public Page<EmployeeDetailsDTO> getEmployeesByCompany(Long companyId, Pageable pageable) {
        List<Outlet> outlets = outletService.findByCompanyId(companyId);
        List<Long> outletIds = outlets.stream()
                .map(Outlet::getOutletid)
                .toList();

        List<UserOutlet> userOutlets = userOutletService.findByOutletIds(outletIds);
        List<Long> userIds = userOutlets.stream()
                .map(UserOutlet::getUserid)
                .distinct()
                .toList();

        List<User> users = userService.findUsersByIds(userIds);
        List<EmployeeDetailsDTO> employees = users.stream()
                .map(user -> new EmployeeDetailsDTO(
                        user.getUserid(),
                        user.getEmail(),
                        null,
                        user.getFullName(),
                        user.getRole(),
                        user.getPhoneNumber()
                ))
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), employees.size());

        List<EmployeeDetailsDTO> pageContent = start < end ?
                employees.subList(start, end) : Collections.emptyList();

        return new PageImpl<>(pageContent, pageable, employees.size());
    }


    /**
     * Gets employees by company with pagination
     *
     * @param companyId Company ID
     * @param page      Page number
     * @param size      Page size
     * @return Page of employee details
     */
    @Override
    public Page<EmployeeDetailsDTO> getEmployeesByCompany(Long companyId, int page, int size) {
        // Use "userid" as default sort for User/Employee entities
        Pageable pageable = PageRequest.of(page, size);
        return getEmployeesByCompany(companyId, pageable);
    }


    /**
     * Retrieves employee details by company ID.
     *
     * @param companyId the ID of the company
     * @return a list of employee details
     */
    private List<Long> getOutletIdsByCompany(Long companyId) {
        List<Outlet> outlets = outletService.findByCompanyId(companyId);
        if (outlets.isEmpty()) {
            throw new ValidationException(Constants.NO_OUTLETS_FOUND);
        }
        return outlets.stream()
                .map(Outlet::getOutletid)
                .toList();
    }

    /**
     * Retrieves employee details by user ID.
     *
     * @param userId the ID of the user
     * @return EmployeeDetailsDTO containing user details
     */
    private EmployeeDetailsDTO getEmployeeDetails(Long userId) {
        User user = userService.findUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(Constants.USER_NOT_FOUND));
        return new EmployeeDetailsDTO(
                user.getUserid(),
                user.getEmail(),
                null,
                user.getFullName(),
                user.getRole(),
                user.getPhoneNumber()
        );
    }

    /**
     * Removes an employee from a company.
     * <p>
     * This method checks if the admin is authorized to remove the employee,
     * retrieves the outlets associated with the company, and removes the user-outlet associations.
     * It also sends a notification email to the employee upon successful removal.
     *
     * @param companyId  the ID of the company
     * @param employeeId the ID of the employee to remove
     * @param adminId    the ID of the admin performing the operation
     * @return {@code true} if removal was successful, {@code false} otherwise
     */
    @Transactional
    @Override
    public boolean removeEmployeeFromCompany(Long companyId, Long employeeId, Long adminId) {
        try {
            LOG.info("Removing employee {} from company {}", employeeId, companyId);

            Company company = companyService.findById(companyId)
                    .orElseThrow(() -> new ValidationException(Constants.COMPANY_NOT_FOUND));

            if (!company.getAdminid().equals(adminId)) {
                LOG.warn("Unauthorized attempt to remove employee: Admin {} is not authorized for company {}",
                        adminId, companyId);
                throw new ValidationException(Constants.UNAUTHORIZED_ACCESS);
            }

            List<Outlet> outlets = outletService.findByCompanyId(companyId);
            List<Long> outletIds = outlets.stream()
                    .map(Outlet::getOutletid)
                    .toList();

            if (outletIds.isEmpty()) {
                LOG.warn("No outlets found for company {}", companyId);
                return false;
            }

            List<UserOutlet> userOutlets = userOutletService.findByUseridAndOutletIds(employeeId, outletIds);

            if (userOutlets.isEmpty()) {
                LOG.warn("No associations found for employee {} in company {}", employeeId, companyId);
                return false;
            }

            userOutletService.deleteByUseridAndOutletIds(employeeId, outletIds);

            User employee = userService.findUserById(employeeId)
                    .orElse(null);
            if (employee != null && employee.getEmail() != null) {
                sendEmployeeRemovalEmail(employee.getEmail(), company.getName());
            }
            publishEmployeeDeletionNotification(employeeId);

            LOG.info("Successfully removed employee {} from company {}", employeeId, companyId);
            return true;
        } catch (Exception e) {
            LOG.error("Failed to remove employee: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Sends a notification email to the employee upon removal from the company.
     *
     * @param employeeEmail the email address of the employee
     * @param companyName   the name of the company
     */
    private void sendEmployeeRemovalEmail(String employeeEmail, String companyName) {
        try {
            emailService.sendHtmlEmail(
                    employeeEmail,
                    "Employment Termination Notice",
                    "employee-removal-template",
                    "companyName",
                    companyName
            );
            LOG.info("Sent employee removal notification email to: {}", employeeEmail);
        } catch (Exception e) {
            LOG.error("Failed to send employee removal email: {}", e.getMessage(), e);
        }
    }

    /**
     * Retrieves employees by company with pagination.
     *
     * @param paginationRequest the pagination request containing page number and size
     * @param securityUser      the authenticated user context
     * @return a page of employee details
     */
    @Override
    public Page<EmployeeDetailsDTO> getEmployeesByCompany(PaginationRequest paginationRequest, SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException("Company ID not found in user context");
        }
        return getEmployeesByCompany(companyId, paginationRequest.toPageable("userid"));
    }

    /**
     * Removes an employee from a company based on the security user context.
     *
     * @param employeeId   the ID of the employee to remove
     * @param securityUser the authenticated user context
     * @return {@code true} if removal was successful, {@code false} otherwise
     */
    @Override
    public boolean removeEmployeeFromCompany(Long employeeId, SecurityUser securityUser) {
        Long companyId = securityUser.companyId();
        if (companyId == null) {
            throw new ValidationException("Company ID not found in user context");
        }
        Long adminId = userService.findByEmail(securityUser.email()).getUserid();
        return removeEmployeeFromCompany(companyId, employeeId, adminId);
    }

    /**
     * Publishes employee deletion notification to the Auth Service.
     *
     * @param employeeId the ID of the employee to be deleted
     */
    private void publishEmployeeDeletionNotification(Long employeeId) {
        try {
            EmployeeDeletionNotificationDTO notification = new EmployeeDeletionNotificationDTO(employeeId);
            sqsProducer.produce(Constants.EMPLOYEE_DELETION_QUEUE, notification);
            LOG.info("Published employee deletion notification for employee {} to Auth Service", employeeId);
        } catch (Exception e) {
            LOG.error("Failed to publish employee deletion notification to Auth Service: {}", e.getMessage(), e);
        }
    }
}
