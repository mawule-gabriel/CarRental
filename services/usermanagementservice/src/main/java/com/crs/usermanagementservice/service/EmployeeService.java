package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.EmployeeDetailsDTO;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.security.SecurityUser;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for managing employee-related operations within a company.
 * <p>
 * Provides methods to retrieve, remove, and paginate employees associated with a specific company.
 * All pagination methods use entity-specific default sorting (userid) for consistent results.
 * </p>
 */
public interface EmployeeService {
    /**
     * Retrieves a list of employees associated with a specific company.
     *
     * @param companyId the ID of the company
     * @return a list of {@link EmployeeDetailsDTO} representing the employees
     */
    List<EmployeeDetailsDTO> getEmployeesByCompany(Long companyId);

    /**
     * Retrieves a paginated list of employees associated with a specific company.
     * Uses default sorting by userid for consistent pagination results.
     *
     * @param companyId the ID of the company
     * @param pageable  pagination information with entity-appropriate sorting
     * @return a {@link Page} of {@link EmployeeDetailsDTO} representing the employees
     */
    Page<EmployeeDetailsDTO> getEmployeesByCompany(Long companyId, Pageable pageable);

    /**
     * Retrieves a paginated list of employees associated with the company of the given security user.
     * Uses enhanced PaginationRequest with userid as default sort field for User/Employee entities.
     *
     * @param paginationRequest the pagination request containing page number, size, and sort information
     * @param securityUser      the security user whose company employees are to be retrieved
     * @return a {@link Page} of {@link EmployeeDetailsDTO} representing the employees
     */
    Page<EmployeeDetailsDTO> getEmployeesByCompany(PaginationRequest paginationRequest, SecurityUser securityUser);

    /**
     * Removes an employee from the company of the given security user.
     * Performs authorization validation and sends notification email upon successful removal.
     *
     * @param employeeId   the ID of the employee to be removed
     * @param securityUser the security user whose company the employee belongs to
     * @return true if the removal was successful, false otherwise
     */
    boolean removeEmployeeFromCompany(Long employeeId, SecurityUser securityUser);

    /**
     * Retrieves a paginated list of employees associated with a specific company.
     * Uses simple page/size parameters with default userid sorting.
     *
     * @param companyId the ID of the company
     * @param page      the page number to retrieve (0-based)
     * @param size      the number of records per page
     * @return a {@link Page} of {@link EmployeeDetailsDTO} representing the employees
     */
    Page<EmployeeDetailsDTO> getEmployeesByCompany(Long companyId, int page, int size);



    /**
     * Removes an employee from a specific company, authorized by the admin with
     * the given admin ID.
     * <p>
     * This method is transactional and intended to be used internally where the
     * admin's identity is known explicitly. Performs comprehensive validation,
     * cleanup of user-outlet associations, and sends notification emails.
     *
     * @param companyId  the ID of the company
     * @param employeeId the ID of the employee to be removed
     * @param adminId    the ID of the admin performing the removal
     * @return true if removal was successful, false otherwise
     */
    @Transactional
    boolean removeEmployeeFromCompany(Long companyId, Long employeeId, Long adminId);
}