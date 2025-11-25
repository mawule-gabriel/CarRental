package com.crs.usermanagementservice.service.impl;

import com.crs.usermanagementservice.dto.EmployeeDetailsDTO;
import com.crs.usermanagementservice.dto.PaginationRequest;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.Outlet;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.entity.UserOutlet;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.*;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Timeout(10)
class EmployeeServiceImplTest {

    @Mock
    private OutletService outletService;

    @Mock
    private UserOutletService userOutletService;

    @Mock
    private UserService userService;

    @Mock
    private CompanyService companyService;

    @Mock
    private SqsProducer sqsProducer;

    @Mock
    private EmailService emailService;

    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        employeeService = spy(new EmployeeServiceImpl(outletService, userOutletService, userService, companyService, emailService, sqsProducer));
    }

    @Test
    void testGetEmployeesByCompanyList() {
        Long companyId = 1L;
        List<Outlet> outlets = createOutlets();
        List<UserOutlet> userOutlets = createUserOutlets();
        User user = createUser(1L, "test@example.com", "John Doe");
        doReturn(outlets).when(outletService).findByCompanyId(companyId);
        doReturn(userOutlets).when(userOutletService).findByOutletIds(anyList());
        doReturn(Optional.of(user)).when(userService).findUserById(1L);
        List<EmployeeDetailsDTO> result = employeeService.getEmployeesByCompany(companyId);
        assertThat(result, hasSize(1));
        assertThat(result.getFirst().userId(), is(1L));
        assertThat(result.getFirst().email(), is("test@example.com"));
        assertThat(result.getFirst().fullName(), is("John Doe"));
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
        verify(userOutletService, atLeast(1)).findByOutletIds(anyList());
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetEmployeesByCompanyListWithDuplicateUsers() {
        Long companyId = 1L;
        List<Outlet> outlets = createOutlets();
        List<UserOutlet> userOutlets = createUserOutletsWithDuplicates();
        User user = createUser(1L, "test@example.com", "John Doe");
        doReturn(outlets).when(outletService).findByCompanyId(companyId);
        doReturn(userOutlets).when(userOutletService).findByOutletIds(anyList());
        doReturn(Optional.of(user)).when(userService).findUserById(1L);
        List<EmployeeDetailsDTO> result = employeeService.getEmployeesByCompany(companyId);
        assertThat(result, hasSize(1));
        assertThat(result.getFirst().userId(), is(1L));
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
        verify(userOutletService, atLeast(1)).findByOutletIds(anyList());
        verify(userService, atLeast(1)).findUserById(1L);
    }

    @Test
    void testGetEmployeesByCompanyPageable() {
        Long companyId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        List<Outlet> outlets = createOutlets();
        List<UserOutlet> userOutlets = createUserOutlets();
        List<User> users = createUsers();
        doReturn(outlets).when(outletService).findByCompanyId(companyId);
        doReturn(userOutlets).when(userOutletService).findByOutletIds(anyList());
        doReturn(users).when(userService).findUsersByIds(anyList());
        Page<EmployeeDetailsDTO> result = employeeService.getEmployeesByCompany(companyId, pageable);
        assertThat(result.getContent(), hasSize(1));
        assertThat(result.getTotalElements(), is(1L));
        assertThat(result.getContent().getFirst().userId(), is(1L));
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
        verify(userOutletService, atLeast(1)).findByOutletIds(anyList());
        verify(userService, atLeast(1)).findUsersByIds(anyList());
    }

    @Test
    void testGetEmployeesByCompanyPageableWithEmptyContent() {
        Long companyId = 1L;
        Pageable pageable = PageRequest.of(1, 10);
        List<Outlet> outlets = createOutlets();
        List<UserOutlet> userOutlets = createUserOutlets();
        List<User> users = createUsers();
        doReturn(outlets).when(outletService).findByCompanyId(companyId);
        doReturn(userOutlets).when(userOutletService).findByOutletIds(anyList());
        doReturn(users).when(userService).findUsersByIds(anyList());
        Page<EmployeeDetailsDTO> result = employeeService.getEmployeesByCompany(companyId, pageable);
        assertThat(result.getContent(), is(empty()));
        assertThat(result.getTotalElements(), is(1L));
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
        verify(userOutletService, atLeast(1)).findByOutletIds(anyList());
        verify(userService, atLeast(1)).findUsersByIds(anyList());
    }

    @Test
    void testGetEmployeesByCompanyPageNumber() {
        Long companyId = 1L;
        int page = 0;
        int size = 10;
        Page<EmployeeDetailsDTO> expectedPage = new PageImpl<>(List.of(new EmployeeDetailsDTO(1L, "test@example.com", null, "John Doe", "Employee", "+1234567890")));
        doReturn(expectedPage).when(employeeService).getEmployeesByCompany(eq(companyId), any(Pageable.class));
        Page<EmployeeDetailsDTO> result = employeeService.getEmployeesByCompany(companyId, page, size);
        assertThat(result.getContent(), hasSize(1));
        assertThat(result.getContent().getFirst().userId(), is(1L));
        verify(employeeService, atLeast(1)).getEmployeesByCompany(eq(companyId), any(Pageable.class));
    }



    @Test
    void testRemoveEmployeeFromCompanySuccess() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        Company company = createCompany(adminId);
        List<Outlet> outlets = createOutlets();
        List<UserOutlet> userOutlets = createUserOutlets();
        User employee = createUser(employeeId, "employee@example.com", "Employee Name");
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(outlets).when(outletService).findByCompanyId(companyId);
        doReturn(userOutlets).when(userOutletService).findByUseridAndOutletIds(eq(employeeId), anyList());
        doNothing().when(userOutletService).deleteByUseridAndOutletIds(eq(employeeId), anyList());
        doReturn(Optional.of(employee)).when(userService).findUserById(employeeId);
        doNothing().when(emailService).sendHtmlEmail("employee@example.com","Employment Termination Notice","employee-removal-template","companyName","Test Company");
        boolean result = employeeService.removeEmployeeFromCompany(companyId, employeeId, adminId);
        assertTrue(result);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
        verify(userOutletService, atLeast(1)).findByUseridAndOutletIds(eq(employeeId), anyList());
        verify(userOutletService, atLeast(1)).deleteByUseridAndOutletIds(eq(employeeId), anyList());
        verify(userService, atLeast(1)).findUserById(employeeId);
        verify(emailService, atLeast(1)).sendHtmlEmail("employee@example.com", "Employment Termination Notice", "employee-removal-template", "companyName", "Test Company");
    }

    @Test
    void testRemoveEmployeeFromCompanyUnauthorized() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        Long wrongAdminId = 4L;
        Company company = createCompany(wrongAdminId);
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        boolean result = employeeService.removeEmployeeFromCompany(companyId, employeeId, adminId);
        assertFalse(result);
        verify(companyService, atLeast(1)).findById(companyId);
    }

    @Test
    void testRemoveEmployeeFromCompanyNotFound() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        doReturn(Optional.empty()).when(companyService).findById(companyId);
        boolean result = employeeService.removeEmployeeFromCompany(companyId, employeeId, adminId);
        assertFalse(result);
        verify(companyService, atLeast(1)).findById(companyId);
    }

    @Test
    void testRemoveEmployeeFromCompanyNoOutlets() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        Company company = createCompany(adminId);
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(Collections.emptyList()).when(outletService).findByCompanyId(companyId);
        boolean result = employeeService.removeEmployeeFromCompany(companyId, employeeId, adminId);
        assertFalse(result);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
    }

    @Test
    void testRemoveEmployeeFromCompanyNoUserOutlets() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        Company company = createCompany(adminId);
        List<Outlet> outlets = createOutlets();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(outlets).when(outletService).findByCompanyId(companyId);
        doReturn(Collections.emptyList()).when(userOutletService).findByUseridAndOutletIds(eq(employeeId), anyList());
        boolean result = employeeService.removeEmployeeFromCompany(companyId, employeeId, adminId);
        assertFalse(result);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
        verify(userOutletService, atLeast(1)).findByUseridAndOutletIds(eq(employeeId), anyList());
    }

    @Test
    void testRemoveEmployeeFromCompanyWithException() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        doThrow(new RuntimeException("Database error")).when(companyService).findById(companyId);
        boolean result = employeeService.removeEmployeeFromCompany(companyId, employeeId, adminId);
        assertFalse(result);
        verify(companyService, atLeast(1)).findById(companyId);
    }

    @Test
    void testRemoveEmployeeFromCompanyWithNullEmployee() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        Company company = createCompany(adminId);
        List<Outlet> outlets = createOutlets();
        List<UserOutlet> userOutlets = createUserOutlets();
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(outlets).when(outletService).findByCompanyId(companyId);
        doReturn(userOutlets).when(userOutletService).findByUseridAndOutletIds(eq(employeeId), anyList());
        doNothing().when(userOutletService).deleteByUseridAndOutletIds(eq(employeeId), anyList());
        doReturn(Optional.empty()).when(userService).findUserById(employeeId);
        boolean result = employeeService.removeEmployeeFromCompany(companyId, employeeId, adminId);
        assertTrue(result);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
        verify(userOutletService, atLeast(1)).findByUseridAndOutletIds(eq(employeeId), anyList());
        verify(userOutletService, atLeast(1)).deleteByUseridAndOutletIds(eq(employeeId), anyList());
        verify(userService, atLeast(1)).findUserById(employeeId);
    }

    @Test
    void testRemoveEmployeeFromCompanyWithNullEmail() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        Company company = createCompany(adminId);
        List<Outlet> outlets = createOutlets();
        List<UserOutlet> userOutlets = createUserOutlets();
        User employee = createUser(employeeId, null, "Employee Name");
        doReturn(Optional.of(company)).when(companyService).findById(companyId);
        doReturn(outlets).when(outletService).findByCompanyId(companyId);
        doReturn(userOutlets).when(userOutletService).findByUseridAndOutletIds(eq(employeeId), anyList());
        doNothing().when(userOutletService).deleteByUseridAndOutletIds(eq(employeeId), anyList());
        doReturn(Optional.of(employee)).when(userService).findUserById(employeeId);
        boolean result = employeeService.removeEmployeeFromCompany(companyId, employeeId, adminId);
        assertTrue(result);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(outletService, atLeast(1)).findByCompanyId(companyId);
        verify(userOutletService, atLeast(1)).findByUseridAndOutletIds(eq(employeeId), anyList());
        verify(userOutletService, atLeast(1)).deleteByUseridAndOutletIds(eq(employeeId), anyList());
        verify(userService, atLeast(1)).findUserById(employeeId);
    }

    @Test
    void testGetEmployeesByCompanyWithPaginationRequest() {
        Long companyId = 1L;
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "userid", "asc");
        SecurityUser securityUser = new SecurityUser(companyId, "admin@example.com", Collections.emptySet());
        Page<EmployeeDetailsDTO> expectedPage = new PageImpl<>(List.of(new EmployeeDetailsDTO(1L, "test@example.com", null, "John Doe", "Employee", "+1234567890")));
        doReturn(expectedPage).when(employeeService).getEmployeesByCompany(eq(companyId), any(Pageable.class));
        Page<EmployeeDetailsDTO> result = employeeService.getEmployeesByCompany(paginationRequest, securityUser);
        assertThat(result.getContent(), hasSize(1));
        assertThat(result.getContent().getFirst().userId(), is(1L));
        verify(employeeService, atLeast(1)).getEmployeesByCompany(eq(companyId), any(Pageable.class));
    }

    @Test
    void testGetEmployeesByCompanyWithPaginationRequestNullCompanyId() {
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "userid", "asc");
        SecurityUser securityUser = new SecurityUser(null, "admin@example.com", Collections.emptySet());
        assertThrows(ValidationException.class, () -> employeeService.getEmployeesByCompany(paginationRequest, securityUser));
    }

    @Test
    void testRemoveEmployeeFromCompanyWithSecurityUser() {
        Long companyId = 1L;
        Long employeeId = 2L;
        Long adminId = 3L;
        SecurityUser securityUser = new SecurityUser(companyId, "admin@example.com", Collections.emptySet());
        User admin = createUser(adminId, "admin@example.com", "Admin Name");
        doReturn(admin).when(userService).findByEmail("admin@example.com");
        doReturn(true).when(employeeService).removeEmployeeFromCompany(companyId, employeeId, adminId);
        boolean result = employeeService.removeEmployeeFromCompany(employeeId, securityUser);
        assertTrue(result);
        verify(userService, atLeast(1)).findByEmail("admin@example.com");
        verify(employeeService, atLeast(1)).removeEmployeeFromCompany(companyId, employeeId, adminId);
    }

    @Test
    void testRemoveEmployeeFromCompanyWithSecurityUserNullCompanyId() {
        Long employeeId = 2L;
        SecurityUser securityUser = new SecurityUser(null, "admin@example.com", Collections.emptySet());
        assertThrows(ValidationException.class, () -> employeeService.removeEmployeeFromCompany(employeeId, securityUser));
    }

    private List<UserOutlet> createUserOutlets() {
        List<UserOutlet> userOutlets = new ArrayList<>();
        userOutlets.add(new UserOutlet(1L, 1L));
        return userOutlets;
    }

    private List<UserOutlet> createUserOutletsWithDuplicates() {
        List<UserOutlet> userOutlets = new ArrayList<>();
        userOutlets.add(new UserOutlet(1L, 1L));
        userOutlets.add(new UserOutlet(1L, 2L));
        return userOutlets;
    }

    private List<Outlet> createOutlets() {
        List<Outlet> outlets = new ArrayList<>();
        Outlet outlet = mock(Outlet.class);
        doReturn(1L).when(outlet).getOutletid();
        outlets.add(outlet);
        return outlets;
    }

    private List<User> createUsers() {
        List<User> users = new ArrayList<>();
        users.add(createUser(1L, "test@example.com", "John Doe"));
        return users;
    }

    private User createUser(Long userId, String email, String fullName) {
        User user = mock(User.class);
        doReturn(userId).when(user).getUserid();
        doReturn(email).when(user).getEmail();
        doReturn(fullName).when(user).getFullName();
        return user;
    }

    private Company createCompany(Long adminId) {
        Company company = mock(Company.class);
        doReturn(adminId).when(company).getAdminid();
        doReturn("Test Company").when(company).getName();
        return company;
    }
}
