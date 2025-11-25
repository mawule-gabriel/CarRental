package com.crs.vehicleservice.controller;

import com.crs.vehicleservice.dto.CreateMaintenanceRequest;
import com.crs.vehicleservice.dto.MaintenanceResponse;
import com.crs.vehicleservice.dto.MaintenanceUpdateRequest;
import com.crs.vehicleservice.enums.MaintenanceStatus;
import com.crs.vehicleservice.enums.MaintenanceType;
import com.crs.vehicleservice.security.SecurityUser;
import com.crs.vehicleservice.service.MaintenanceService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Timeout(10)
class MaintenanceControllerTests {

    @Mock
    private MaintenanceService maintenanceService;

    private MaintenanceController maintenanceController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        maintenanceController = new MaintenanceController(maintenanceService);
    }

    @Test
    void scheduleMaintenanceReturnsMaintenanceResponse() {
        CreateMaintenanceRequest request = new CreateMaintenanceRequest(1L, MaintenanceType.OIL_CHANGE, "Test maintenance", "John Doe", LocalDate.now().plusDays(1), BigDecimal.valueOf(100.00), "Test notes");
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",null, authorities);
        MaintenanceResponse expectedResponse = new MaintenanceResponse(1L, MaintenanceType.OIL_CHANGE, "Test Vehicle", LocalDate.now().plusDays(1), "John Doe", "Test notes", MaintenanceStatus.UPCOMING);
        when(maintenanceService.scheduleMaintenance(any(CreateMaintenanceRequest.class), any(SecurityUser.class))).thenReturn(expectedResponse);
        MaintenanceResponse result = maintenanceController.scheduleMaintenance(request, securityUser);
        assertNotNull(result);
        assertEquals(expectedResponse.id(), result.id());
        assertEquals(expectedResponse.maintenanceType(), result.maintenanceType());
        assertEquals(expectedResponse.vehicle(), result.vehicle());
        assertEquals(expectedResponse.scheduledDate(), result.scheduledDate());
        assertEquals(expectedResponse.assignedTo(), result.assignedTo());
        assertEquals(expectedResponse.notes(), result.notes());
        assertEquals(expectedResponse.status(), result.status());
        verify(maintenanceService, atLeast(1)).scheduleMaintenance(request, securityUser);
    }

    @Test
    void findOutletMaintenancesReturnsPageOfMaintenanceResponse() {
        Pageable pageable = mock(Pageable.class);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",  null, authorities);        List<MaintenanceResponse> maintenanceList = new ArrayList<>();
        maintenanceList.add(new MaintenanceResponse(1L, MaintenanceType.OIL_CHANGE, "Test Vehicle", LocalDate.now().plusDays(1), "John Doe", "Test notes", MaintenanceStatus.UPCOMING));
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(maintenanceList);
        when(maintenanceService.findOutletMaintenances(any(Pageable.class), any(SecurityUser.class))).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = maintenanceController.findOutletMaintenances(pageable, securityUser);
        assertNotNull(result);
        assertEquals(expectedPage.getContent().size(), result.getContent().size());
        assertEquals(expectedPage.getTotalElements(), result.getTotalElements());
        verify(maintenanceService, atLeast(1)).findOutletMaintenances(pageable, securityUser);
    }

    @Test
    void cancelMaintenanceReturnsMaintenanceResponse() {
        Long maintenanceId = 1L;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",  null, authorities);        MaintenanceResponse expectedResponse = new MaintenanceResponse(1L, MaintenanceType.OIL_CHANGE, "Test Vehicle", LocalDate.now().plusDays(1), "John Doe", "Test notes", MaintenanceStatus.CANCELLED);
        when(maintenanceService.cancelMaintenance(any(Long.class), any(SecurityUser.class))).thenReturn(expectedResponse);
        MaintenanceResponse result = maintenanceController.cancelMaintenance(maintenanceId, securityUser);
        assertNotNull(result);
        assertEquals(expectedResponse.id(), result.id());
        assertEquals(expectedResponse.status(), result.status());
        verify(maintenanceService, atLeast(1)).cancelMaintenance(maintenanceId, securityUser);
    }

    @Test
    void completeMaintenanceReturnsMaintenanceResponse() {
        Long maintenanceId = 1L;
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",  null, authorities);        MaintenanceResponse expectedResponse = new MaintenanceResponse(1L, MaintenanceType.OIL_CHANGE, "Test Vehicle", LocalDate.now().plusDays(1), "John Doe", "Test notes", MaintenanceStatus.COMPLETED);
        when(maintenanceService.completeMaintenance(any(Long.class), any(SecurityUser.class))).thenReturn(expectedResponse);
        MaintenanceResponse result = maintenanceController.completeMaintenance(maintenanceId, securityUser);
        assertNotNull(result);
        assertEquals(expectedResponse.id(), result.id());
        assertEquals(expectedResponse.status(), result.status());
        verify(maintenanceService, atLeast(1)).completeMaintenance(maintenanceId, securityUser);
    }

    @Test
    void updateMaintenanceReturnsMaintenanceResponse() {
        Long maintenanceId = 1L;
        MaintenanceUpdateRequest request = new MaintenanceUpdateRequest("Jane Doe", LocalDate.now().plusDays(2), "Updated notes", MaintenanceStatus.IN_PROGRESS);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",  null, authorities);        MaintenanceResponse expectedResponse = new MaintenanceResponse(1L, MaintenanceType.OIL_CHANGE, "Test Vehicle", LocalDate.now().plusDays(2), "Jane Doe", "Updated notes", MaintenanceStatus.IN_PROGRESS);
        when(maintenanceService.updateMaintenance(any(Long.class), any(MaintenanceUpdateRequest.class), any(SecurityUser.class))).thenReturn(expectedResponse);
        MaintenanceResponse result = maintenanceController.updateMaintenance(maintenanceId, request, securityUser);
        assertNotNull(result);
        assertEquals(expectedResponse.id(), result.id());
        assertEquals(expectedResponse.assignedTo(), result.assignedTo());
        assertEquals(expectedResponse.notes(), result.notes());
        assertEquals(expectedResponse.status(), result.status());
        verify(maintenanceService, atLeast(1)).updateMaintenance(maintenanceId, request, securityUser);
    }

    @Test
    void exportCarsToCsvReturnsResponseEntity() {
        HttpServletResponse response = mock(HttpServletResponse.class);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",  null, authorities);        InputStreamResource inputStreamResource = new InputStreamResource(new ByteArrayInputStream("test,data".getBytes()));
        ResponseEntity<InputStreamResource> expectedResponse = ResponseEntity.ok(inputStreamResource);
        when(maintenanceService.exportMaintenancesToCsv(any(HttpServletResponse.class), any(SecurityUser.class))).thenReturn(expectedResponse);
        ResponseEntity<InputStreamResource> result = maintenanceController.exportCarsToCsv(response, securityUser);
        assertNotNull(result);
        assertThat(result.getBody(), is(notNullValue()));
        verify(maintenanceService, atLeast(1)).exportMaintenancesToCsv(response, securityUser);
    }

    @Test
    void getAllMaintenancesReturnsPageOfMaintenanceResponse() {
        Pageable pageable = mock(Pageable.class);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",  null, authorities);        List<MaintenanceResponse> maintenanceList = new ArrayList<>();
        maintenanceList.add(new MaintenanceResponse(1L, MaintenanceType.OIL_CHANGE, "Test Vehicle", LocalDate.now().plusDays(1), "John Doe", "Test notes", MaintenanceStatus.UPCOMING));
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(maintenanceList);
        when(maintenanceService.getAllMaintenances(any(Pageable.class), any(SecurityUser.class))).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = maintenanceController.getAllMaintenances(pageable, securityUser);
        assertNotNull(result);
        assertEquals(expectedPage.getContent().size(), result.getContent().size());
        assertEquals(expectedPage.getTotalElements(), result.getTotalElements());
        verify(maintenanceService, atLeast(1)).getAllMaintenances(pageable, securityUser);
    }

    @Test
    void getMaintenanceByVehicleReturnsPageOfMaintenanceResponse() {
        String searchParam = "vehicleId123";
        Pageable pageable = mock(Pageable.class);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",  null, authorities);        List<MaintenanceResponse> maintenanceList = new ArrayList<>();
        maintenanceList.add(new MaintenanceResponse(1L, MaintenanceType.OIL_CHANGE, "Test Vehicle", LocalDate.now().plusDays(1), "John Doe", "Test notes", MaintenanceStatus.UPCOMING));
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(maintenanceList);
        when(maintenanceService.searchMaintenance(any(String.class), any(Pageable.class), any(SecurityUser.class))).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = maintenanceController.getMaintenanceByVehicle(searchParam, pageable, securityUser);
        assertNotNull(result);
        assertEquals(expectedPage.getContent().size(), result.getContent().size());
        assertEquals(expectedPage.getTotalElements(), result.getTotalElements());
        verify(maintenanceService, atLeast(1)).searchMaintenance(searchParam, pageable, securityUser);
    }

    @Test
    void getByStatusReturnsPageOfMaintenanceResponse() {
        MaintenanceStatus status = MaintenanceStatus.UPCOMING;
        Pageable pageable = mock(Pageable.class);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_FLEETMANAGER"));
        SecurityUser securityUser = new SecurityUser(1L, "test@example.com",  null, authorities);        List<MaintenanceResponse> maintenanceList = new ArrayList<>();
        maintenanceList.add(new MaintenanceResponse(1L, MaintenanceType.OIL_CHANGE, "Test Vehicle", LocalDate.now().plusDays(1), "John Doe", "Test notes", MaintenanceStatus.UPCOMING));
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(maintenanceList);
        when(maintenanceService.getByStatus(any(MaintenanceStatus.class), any(Pageable.class), any(SecurityUser.class))).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = maintenanceController.getByStatus(status, pageable, securityUser);
        assertNotNull(result);
        assertEquals(expectedPage.getContent().size(), result.getContent().size());
        assertEquals(expectedPage.getTotalElements(), result.getTotalElements());
        verify(maintenanceService, atLeast(1)).getByStatus(status, pageable, securityUser);
    }

    @Test
    void scheduleMaintenanceWithBusinessAdminAuthorityReturnsMaintenanceResponse() {
        CreateMaintenanceRequest request = new CreateMaintenanceRequest(1L, MaintenanceType.BRAKE_INSPECTION, "Emergency repair", "Emergency Team", LocalDate.now().plusDays(1), BigDecimal.valueOf(500.00), "Urgent repair needed");
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN"));
        SecurityUser securityUser = new SecurityUser(2L, "admin@example.com",null, authorities);
        MaintenanceResponse expectedResponse = new MaintenanceResponse(2L, MaintenanceType.BRAKE_INSPECTION, "Emergency Vehicle", LocalDate.now().plusDays(1), "Emergency Team", "Urgent repair needed", MaintenanceStatus.UPCOMING);
        when(maintenanceService.scheduleMaintenance(any(CreateMaintenanceRequest.class), any(SecurityUser.class))).thenReturn(expectedResponse);
        MaintenanceResponse result = maintenanceController.scheduleMaintenance(request, securityUser);
        assertNotNull(result);
        assertEquals(expectedResponse.id(), result.id());
        assertEquals(expectedResponse.maintenanceType(), result.maintenanceType());
        assertEquals(expectedResponse.vehicle(), result.vehicle());
        verify(maintenanceService, atLeast(1)).scheduleMaintenance(request, securityUser);
    }

    @Test
    void getByStatusWithCompletedStatusReturnsPageOfMaintenanceResponse() {
        MaintenanceStatus status = MaintenanceStatus.COMPLETED;
        Pageable pageable = mock(Pageable.class);
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN"));
        SecurityUser securityUser = new SecurityUser(1L, "admin@example.com",null, authorities);
        List<MaintenanceResponse> maintenanceList = new ArrayList<>();
        maintenanceList.add(new MaintenanceResponse(3L, MaintenanceType.TIRE_ROTATION, "Completed Vehicle", LocalDate.now().minusDays(1), "Technician", "Maintenance completed", MaintenanceStatus.COMPLETED));
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(maintenanceList);
        when(maintenanceService.getByStatus(any(MaintenanceStatus.class), any(Pageable.class), any(SecurityUser.class))).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = maintenanceController.getByStatus(status, pageable, securityUser);
        assertNotNull(result);
        assertEquals(expectedPage.getContent().size(), result.getContent().size());
        assertEquals(MaintenanceStatus.COMPLETED, result.getContent().getFirst().status());
        verify(maintenanceService, atLeast(1)).getByStatus(status, pageable, securityUser);
    }
}
