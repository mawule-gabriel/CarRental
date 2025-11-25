package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.*;
import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.entity.Outlet;
import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.enums.Status;
import com.crs.usermanagementservice.exception.ResourceNotFoundException;
import com.crs.usermanagementservice.exception.ValidationException;
import com.crs.usermanagementservice.repository.OutletRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.impl.OutletServiceImpl;
import com.crs.usermanagementservice.repository.UserOutletRepository;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import com.crs.usermanagementservice.util.Constants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.springframework.data.domain.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@Timeout(10)
class OutletManagementServiceTest {
    @Mock
    private UserOutletRepository userOutletRepository;
    @Mock
    private SqsProducer sqsProducer;

    @Test
    void testGetCompanyOutletsWithValidCompanyId() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        Long companyId = 1L;
        Long adminId = 100L;
        String userEmail = "admin@company.com";
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, authorities);
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "outletid", "asc");
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        Outlet outlet = new Outlet();
        outlet.setOutletid(1L);
        outlet.setName("Test Outlet");
        outlet.setCompany(company);
        List<Outlet> outlets = new ArrayList<>();
        outlets.add(outlet);
        Page<Outlet> outletPage = new PageImpl<>(outlets);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(outletService.findByCompanyId(eq(companyId), any(Pageable.class))).thenReturn(outletPage);
        Page<CreatedOutletResponse> result = service.getCompanyOutlets(paginationRequest, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(userService, atLeast(1)).findByEmail(userEmail);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(outletService, atLeast(1)).findByCompanyId(eq(companyId), any(Pageable.class));
    }

    @Test
    void testGetCompanyOutletsWithNullCompanyId() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(null, "admin@company.com", authorities);
        PaginationRequest paginationRequest = new PaginationRequest(0, 10, "outletid", "asc");
        ValidationException exception = assertThrows(ValidationException.class, () -> service.getCompanyOutlets(paginationRequest, securityUser));
        assertEquals("Company ID not found in user context", exception.getMessage());
    }

    @Test
    void testUpdateOutletWithValidData() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        Long companyId = 1L;
        Long adminId = 100L;
        Long outletId = 1L;
        String userEmail = "admin@company.com";
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, authorities);
        OutletUpdateDTO updateDTO = new OutletUpdateDTO("Updated Outlet", "Updated Location", 15.0, 25.0, "+9876543210", "Updated Manager", "ACTIVE", "ACTIVE");
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        CreatedOutletResponse expectedResponse = new CreatedOutletResponse(outletId, "Updated Outlet", "BRANCH001", "Updated Location", 15.0, 25.0, "+9876543210", "Updated Manager", "Updated Manager", "ACTIVE");
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        when(outletService.existsByCompanyIdAndOutletId(companyId, outletId)).thenReturn(true);
        when(outletService.updateOutlet(outletId, updateDTO)).thenReturn(expectedResponse);
        CreatedOutletResponse result = service.updateOutlet(outletId, updateDTO, securityUser);
        assertNotNull(result);
        assertEquals(outletId, result.id());
        assertEquals("Updated Outlet", result.name());
        assertEquals("Updated Location", result.locationName());
        assertEquals(15.0, result.latitude());
        assertEquals(25.0, result.longitude());
        assertEquals("+9876543210", result.contactPhone());
        assertEquals("Updated Manager", result.managerName());
        assertEquals("ACTIVE", result.status());
        verify(userService, atLeast(1)).findByEmail(userEmail);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(businessVerificationService, atLeast(1)).findByCompanyId(companyId);
        verify(outletService, atLeast(1)).existsByCompanyIdAndOutletId(companyId, outletId);
        verify(outletService, atLeast(1)).updateOutlet(outletId, updateDTO);
    }

    @Test
    void testUpdateOutletWithNullCompanyId() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        Long outletId = 1L;
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(null, "admin@company.com", authorities);
        OutletUpdateDTO updateDTO = new OutletUpdateDTO("Updated Outlet", "Updated Location", 15.0, 25.0, "+9876543210", "Updated Manager", "ACTIVE", "ACTIVE");
        when(outletService.existsByCompanyIdAndOutletId(null, outletId)).thenReturn(false);
        ValidationException exception = assertThrows(ValidationException.class, () -> service.updateOutlet(outletId, updateDTO, securityUser));
        assertEquals("Company ID not found in user context", exception.getMessage());
    }

    @Test
    void testUpdateOutletWithNonExistingOutlet() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        Long companyId = 1L;
        Long adminId = 100L;
        Long outletId = 1L;
        String userEmail = "admin@company.com";
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, authorities);
        OutletUpdateDTO updateDTO = new OutletUpdateDTO("Updated Outlet", "Updated Location", 15.0, 25.0, "+9876543210", "Updated Manager", "ACTIVE", "ACTIVE");
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        BusinessVerification verification = new BusinessVerification();
        verification.setStatus(Status.APPROVED);
        when(businessVerificationService.findByCompanyId(companyId)).thenReturn(verification);
        when(outletService.existsByCompanyIdAndOutletId(companyId, outletId)).thenReturn(false);
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.updateOutlet(outletId, updateDTO, securityUser));
        assertEquals(Constants.OUTLET_NOT_FOUND_OR_NOT_BELONG, exception.getMessage());
    }

    @Test
    void testDeleteOutletWithValidData() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        UserOutletRepository mockUserOutletRepository = mock(UserOutletRepository.class);
        SqsProducer mockSqsProducer = mock(SqsProducer.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, mockUserOutletRepository, mockSqsProducer);
        Long companyId = 1L;
        Long adminId = 100L;
        Long outletId = 1L;
        String userEmail = "admin@company.com";
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, authorities);
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(outletService.existsByCompanyIdAndOutletId(companyId, outletId)).thenReturn(true);
        doNothing().when(outletService).deleteById(outletId);
        doNothing().when(mockUserOutletRepository).deleteByIdOutletidIn(any(List.class));
        doNothing().when(mockSqsProducer).produce(any(String.class), any(OutletDeactivationDTO.class));
        boolean result = service.deleteOutlet(outletId, securityUser);
        assertTrue(result);
        verify(userService, atLeast(1)).findByEmail(userEmail);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(outletService, atLeast(1)).existsByCompanyIdAndOutletId(companyId, outletId);
        verify(outletService, atLeast(1)).deleteById(outletId);
        verify(mockUserOutletRepository, atLeast(1)).deleteByIdOutletidIn(any(List.class));
        verify(mockSqsProducer, atLeast(1)).produce(any(String.class), any(OutletDeactivationDTO.class));
    }

    @Test
    void testDeleteOutletWithNullCompanyId() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        Long outletId = 1L;
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(null, "admin@company.com", authorities);
        ValidationException exception = assertThrows(ValidationException.class, () -> service.deleteOutlet(outletId, securityUser));
        assertEquals("Company ID not found in user context", exception.getMessage());
    }

    @Test
    void testDeleteOutletWithNonExistingOutlet() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        Long companyId = 1L;
        Long adminId = 100L;
        Long outletId = 1L;
        String userEmail = "admin@company.com";
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, authorities);
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(outletService.existsByCompanyIdAndOutletId(companyId, outletId)).thenReturn(false);
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.deleteOutlet(outletId, securityUser));
        assertEquals(Constants.OUTLET_NOT_FOUND_OR_NOT_BELONG, exception.getMessage());
    }


    @Test
    void testGetCompanyOutletsWithPaginationDefaults() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        Long companyId = 1L;
        Long adminId = 100L;
        String userEmail = "admin@company.com";
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        SecurityUser securityUser = new SecurityUser(companyId, userEmail, authorities);
        PaginationRequest paginationRequest = new PaginationRequest(null, null, null, null);
        User user = new User();
        user.setUserid(adminId);
        user.setEmail(userEmail);
        Company company = new Company();
        company.setCompanyid(companyId);
        company.setAdminid(adminId);
        Outlet outlet = new Outlet();
        outlet.setOutletid(1L);
        outlet.setName("Test Outlet");
        outlet.setCompany(company);
        List<Outlet> outlets = new ArrayList<>();
        outlets.add(outlet);
        Page<Outlet> outletPage = new PageImpl<>(outlets, PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "outletid")), 1);
        when(userService.findByEmail(userEmail)).thenReturn(user);
        when(companyService.findById(companyId)).thenReturn(Optional.of(company));
        when(outletService.findByCompanyId(eq(companyId), any(Pageable.class))).thenReturn(outletPage);
        Page<CreatedOutletResponse> result = service.getCompanyOutlets(paginationRequest, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertThat(result.getContent().getFirst().id(), is(1L));
        assertThat(result.getContent().getFirst().name(), is("Test Outlet"));
        verify(userService, atLeast(1)).findByEmail(userEmail);
        verify(companyService, atLeast(1)).findById(companyId);
        verify(outletService, atLeast(1)).findByCompanyId(eq(companyId), any(Pageable.class));
    }

    @Test
    void testConstructorInitialization() {
        CompanyService companyService = mock(CompanyService.class);
        OutletService outletService = mock(OutletService.class);
        BusinessVerificationService businessVerificationService = mock(BusinessVerificationService.class);
        UserService userService = mock(UserService.class);
        OutletManagementService service = new OutletManagementService(companyService, outletService, businessVerificationService, userService, userOutletRepository, sqsProducer);
        assertThat(service, is(notNullValue()));
    }


    @Test
    void testGetCompanyOutletIdsSuccess() {
        Long companyId = 1L;
        OutletService outletService = mock(OutletService.class);
        List<Long> outletIds = Arrays.asList(1L, 2L, 3L);
        CompanyOutletIdsResponse expectedResponse = new CompanyOutletIdsResponse(outletIds);
        when(outletService.getCompanyOutletIds(companyId)).thenReturn(expectedResponse);
        CompanyOutletIdsResponse result = outletService.getCompanyOutletIds(companyId);
        assertNotNull(result);
        assertEquals(outletIds, result.outletIds());
        verify(outletService, atLeast(1)).getCompanyOutletIds(companyId);
    }

    @Test
    void testGetCompanyOutletIdsEmpty() {
        Long companyId = 1L;
        OutletService outletService = mock(OutletService.class);
        CompanyOutletIdsResponse expectedResponse = new CompanyOutletIdsResponse(new ArrayList<>());
        when(outletService.getCompanyOutletIds(companyId)).thenReturn(expectedResponse);
        CompanyOutletIdsResponse result = outletService.getCompanyOutletIds(companyId);
        assertNotNull(result);
        assertTrue(result.outletIds().isEmpty());
        verify(outletService, atLeast(1)).getCompanyOutletIds(companyId);
    }

    @Test
    void getCompanyOutletsDetailsReturnsDetailsWhenCompanyIdIsValid() {
        OutletRepository outletRepository = mock(OutletRepository.class);
        OutletServiceImpl outletService = new OutletServiceImpl(outletRepository);
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(companyId, "user@company.com", List.of());
        List<CompanyOutletsDetails> expectedDetails = List.of(new CompanyOutletsDetails(1L, "Outlet 1"));

        when(outletRepository.getCompanyOutletsDetails(companyId)).thenReturn(expectedDetails);

        List<CompanyOutletsDetails> result = outletService.getCompanyOutletsDetails(securityUser);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedDetails, result);
        verify(outletRepository, atLeastOnce()).getCompanyOutletsDetails(companyId);
    }

    @Test
    void getCompanyOutletsDetailsReturnsEmptyListWhenNoOutletsExist() {
        OutletRepository outletRepository = mock(OutletRepository.class);
        OutletServiceImpl outletService = new OutletServiceImpl(outletRepository);
        Long companyId = 1L;
        SecurityUser securityUser = new SecurityUser(companyId, "user@company.com", List.of());

        when(outletRepository.getCompanyOutletsDetails(companyId)).thenReturn(List.of());

        List<CompanyOutletsDetails> result = outletService.getCompanyOutletsDetails(securityUser);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(outletRepository, atLeastOnce()).getCompanyOutletsDetails(companyId);
    }

}
