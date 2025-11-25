package com.crs.vehicleservice.service.impl;

import com.crs.vehicleservice.dto.*;
import com.crs.vehicleservice.entity.Car;
import com.crs.vehicleservice.entity.Maintenance;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.enums.MaintenanceStatus;
import com.crs.vehicleservice.enums.MaintenanceType;
import com.crs.vehicleservice.exception.InternalServerErrorException;
import com.crs.vehicleservice.exception.UnauthorizedException;
import com.crs.vehicleservice.repository.MaintenanceRepository;
import com.crs.vehicleservice.security.SecurityUser;
import com.crs.vehicleservice.service.CarService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@Timeout(10)
class MaintenanceServiceImplTests {

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Mock
    private CarService carService;

    private MaintenanceServiceImpl maintenanceService;

    private SecurityUser securityUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        maintenanceService = spy(new MaintenanceServiceImpl(maintenanceRepository, carService));
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        securityUser = new SecurityUser(1L, "test@example.com",null, authorities);
    }

    @Test
    void testScheduleMaintenanceSuccess() {
        CreateMaintenanceRequest request = new CreateMaintenanceRequest(1L, MaintenanceType.OIL_CHANGE, "Oil change description", "John Doe", LocalDate.now().plusDays(1), new BigDecimal("100.00"), "Test notes");
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance savedMaintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(request.scheduledDate()).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(carService.getCarById(1L, securityUser)).thenReturn(car);
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(savedMaintenance);
        MaintenanceResponse result = maintenanceService.scheduleMaintenance(request, securityUser);
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(MaintenanceType.OIL_CHANGE, result.maintenanceType());
        assertEquals("Toyota Camry (2020)", result.vehicle());
        assertEquals(MaintenanceStatus.UPCOMING, result.status());
        verify(carService, atLeast(1)).getCarById(1L, securityUser);
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }

    @Test
    void testScheduleMaintenanceUnauthorizedOutlet() {
        CreateMaintenanceRequest request = new CreateMaintenanceRequest(1L, MaintenanceType.OIL_CHANGE, "Oil change description", "John Doe", LocalDate.now().plusDays(1), new BigDecimal("100.00"), "Test notes");
        Car car = Car.builder().carId(1L).outletId(2L).brand("Toyota").model("Camry").year(2020).build();
        when(carService.getCarById(1L, securityUser)).thenReturn(car);
        assertThrows(UnauthorizedException.class, () -> maintenanceService.scheduleMaintenance(request, securityUser));
    }

    @Test
    void testFindOutletMaintenances() {
        Pageable pageable = PageRequest.of(0, 10);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        List<Maintenance> maintenances = List.of(maintenance);
        Page<Maintenance> maintenancePage = new PageImpl<>(maintenances, pageable, 1);
        when(maintenanceRepository.findMaintenancesByOutletId(1L, pageable)).thenReturn(maintenancePage);
        Page<MaintenanceResponse> result = maintenanceService.findOutletMaintenances(pageable, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().id());
        verify(maintenanceRepository, atLeast(1)).findMaintenancesByOutletId(1L, pageable);
    }

    @Test
    void testCancelMaintenanceSuccess() {
        Long maintenanceId = 1L;
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        MaintenanceResponse result = maintenanceService.cancelMaintenance(maintenanceId, securityUser);
        assertNotNull(result);
        assertEquals(MaintenanceStatus.CANCELLED, maintenance.getStatus());
        verify(maintenanceRepository, atLeast(1)).findById(maintenanceId);
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }

    @Test
    void testCancelMaintenanceNotFound() {
        Long maintenanceId = 1L;
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> maintenanceService.cancelMaintenance(maintenanceId, securityUser));
    }

    @Test
    void testCancelMaintenanceUnauthorizedOutlet() {
        Long maintenanceId = 1L;
        Car car = Car.builder().carId(1L).outletId(2L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        assertThrows(UnauthorizedException.class, () -> maintenanceService.cancelMaintenance(maintenanceId, securityUser));
    }

    @Test
    void testCompleteMaintenanceSuccess() {
        Long maintenanceId = 1L;
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        CarUpdateRequest request = CarUpdateRequest.builder().status(CarStatus.AVAILABLE).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.IN_PROGRESS).scheduledDate(LocalDate.now()).cost(new BigDecimal("100.00")).notes("Test notes").build();
        CarResponse carResponse = new CarResponse(1L,null, null, null, null, 2020, "White", "Toyota", "Camry", null, new BigDecimal("50.00"), "Location",null, new ArrayList<>(),null, null, null, null,3);
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        when(carService.getCarById(1L, securityUser)).thenReturn(car);
        when(carService.updateCar(1L, request, securityUser)).thenReturn(carResponse);
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        MaintenanceResponse result = maintenanceService.completeMaintenance(maintenanceId, securityUser);
        assertNotNull(result);
        assertEquals(MaintenanceStatus.COMPLETED, maintenance.getStatus());
        verify(maintenanceRepository, atLeast(1)).findById(maintenanceId);
        verify(carService, atLeast(1)).getCarById(1L, securityUser);
        verify(carService, atLeast(1)).updateCar(1L,request, securityUser);
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }

    @Test
    void testCompleteMaintenanceNotFound() {
        Long maintenanceId = 1L;
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> maintenanceService.completeMaintenance(maintenanceId, securityUser));
    }

    @Test
    void testCompleteMaintenanceUnauthorizedOutlet() {
        Long maintenanceId = 1L;
        Car car = Car.builder().carId(1L).outletId(2L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.IN_PROGRESS).scheduledDate(LocalDate.now()).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        assertThrows(UnauthorizedException.class, () -> maintenanceService.completeMaintenance(maintenanceId, securityUser));
    }

    @Test
    void testUpdateMaintenanceSuccess() {
        Long maintenanceId = 1L;
        MaintenanceUpdateRequest request = new MaintenanceUpdateRequest("Jane Doe", LocalDate.now().plusDays(2), "Updated notes", MaintenanceStatus.IN_PROGRESS);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        MaintenanceResponse result = maintenanceService.updateMaintenance(maintenanceId, request, securityUser);
        assertNotNull(result);
        verify(maintenanceRepository, atLeast(1)).findById(maintenanceId);
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }

    @Test
    void testUpdateMaintenanceNotFound() {
        Long maintenanceId = 1L;
        MaintenanceUpdateRequest request = new MaintenanceUpdateRequest("Jane Doe", LocalDate.now().plusDays(2), "Updated notes", MaintenanceStatus.IN_PROGRESS);
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> maintenanceService.updateMaintenance(maintenanceId, request, securityUser));
    }

    @Test
    void testUpdateMaintenanceUnauthorizedOutlet() {
        Long maintenanceId = 1L;
        MaintenanceUpdateRequest request = new MaintenanceUpdateRequest("Jane Doe", LocalDate.now().plusDays(2), "Updated notes", MaintenanceStatus.IN_PROGRESS);
        Car car = Car.builder().carId(1L).outletId(2L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        assertThrows(UnauthorizedException.class, () -> maintenanceService.updateMaintenance(maintenanceId, request, securityUser));
    }

    @Test
    void testUpdateCarStatusForMaintenanceWithRentedCar() {
        Car rentedCar = Car.builder().carId(1L).outletId(1L).status(CarStatus.RENTED).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(rentedCar).maintenanceType(MaintenanceType.OIL_CHANGE).status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now()).build();
        List<Maintenance> maintenances = List.of(maintenance);
        when(maintenanceRepository.findAllUpcomingByScheduledDate(any(LocalDate.class))).thenReturn(maintenances);
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        maintenanceService.updateCarStatusForMaintenance();
        verify(maintenanceRepository, atLeast(1)).findAllUpcomingByScheduledDate(any(LocalDate.class));
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }

    @Test
    void testUpdateCarStatusForMaintenanceWithInMaintenanceCar() {
        Car inMaintenanceCar = Car.builder().carId(1L).outletId(1L).status(CarStatus.IN_MAINTENANCE).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(inMaintenanceCar).maintenanceType(MaintenanceType.OIL_CHANGE).status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now()).build();
        List<Maintenance> maintenances = List.of(maintenance);
        when(maintenanceRepository.findAllUpcomingByScheduledDate(any(LocalDate.class))).thenReturn(maintenances);
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        maintenanceService.updateCarStatusForMaintenance();
        verify(maintenanceRepository, atLeast(1)).findAllUpcomingByScheduledDate(any(LocalDate.class));
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }


    @Test
    void testExportMaintenancesToCsvException() {
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(maintenanceRepository.findMaintenancesByOutletId(anyLong(), any(Pageable.class))).thenThrow(new RuntimeException("Database error"));
        assertThrows(InternalServerErrorException.class, () -> maintenanceService.exportMaintenancesToCsv(response, securityUser));
    }

    @Test
    void testGetAllMaintenances() {
        Pageable pageable = PageRequest.of(0, 10);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        List<Maintenance> maintenances = List.of(maintenance);
        Page<Maintenance> maintenancePage = new PageImpl<>(maintenances, pageable, 1);
        when(maintenanceRepository.findAll(pageable)).thenReturn(maintenancePage);
        Page<MaintenanceResponse> result = maintenanceService.getAllMaintenances(pageable, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().id());
        verify(maintenanceRepository, atLeast(1)).findAll(pageable);
    }

    @Test
    void testSearchMaintenance() {
        String searchParam = "Toyota";
        Pageable pageable = PageRequest.of(0, 10);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        List<Maintenance> maintenances = List.of(maintenance);
        Page<Maintenance> maintenancePage = new PageImpl<>(maintenances, pageable, 1);
        when(maintenanceRepository.searchMaintenance(searchParam, 1L, pageable)).thenReturn(maintenancePage);
        Page<MaintenanceResponse> result = maintenanceService.searchMaintenance(searchParam, pageable, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().id());
        verify(maintenanceRepository, atLeast(1)).searchMaintenance(searchParam, 1L, pageable);
    }

    @Test
    void testGetByStatus() {
        MaintenanceStatus status = MaintenanceStatus.UPCOMING;
        Pageable pageable = PageRequest.of(0, 10);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        List<Maintenance> maintenances = List.of(maintenance);
        Page<Maintenance> maintenancePage = new PageImpl<>(maintenances, pageable, 1);
        when(maintenanceRepository.findMaintenanceByOutletIdAndStatus(status,1L, pageable)).thenReturn(maintenancePage);
        Page<MaintenanceResponse> result = maintenanceService.getByStatus(status, pageable, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().getFirst().id());
        verify(maintenanceRepository, atLeast(1)).findMaintenanceByOutletIdAndStatus(status,1L, pageable);
    }

    @Test
    void testUpdateMaintenanceDetailsWithAllFields() {
        Long maintenanceId = 1L;
        MaintenanceUpdateRequest request = new MaintenanceUpdateRequest("Jane Doe", LocalDate.now().plusDays(2), "Updated notes", MaintenanceStatus.IN_PROGRESS);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        maintenanceService.updateMaintenance(maintenanceId, request, securityUser);
        verify(maintenanceRepository, atLeast(1)).findById(maintenanceId);
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }

    @Test
    void testUpdateMaintenanceDetailsWithNullValues() {
        Long maintenanceId = 1L;
        MaintenanceUpdateRequest request = new MaintenanceUpdateRequest(null, null, null, null);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        maintenanceService.updateMaintenance(maintenanceId, request, securityUser);
        verify(maintenanceRepository, atLeast(1)).findById(maintenanceId);
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }

    @Test
    void testUpdateMaintenanceDetailsWithEmptyStrings() {
        Long maintenanceId = 1L;
        MaintenanceUpdateRequest request = new MaintenanceUpdateRequest("", LocalDate.now().plusDays(2), "", MaintenanceStatus.IN_PROGRESS);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(MaintenanceType.OIL_CHANGE).description("Oil change description").assignedTo("John Doe").vehicle("Toyota Camry (2020)").status(MaintenanceStatus.UPCOMING).scheduledDate(LocalDate.now().plusDays(1)).cost(new BigDecimal("100.00")).notes("Test notes").build();
        when(maintenanceRepository.findById(maintenanceId)).thenReturn(Optional.of(maintenance));
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        maintenanceService.updateMaintenance(maintenanceId, request, securityUser);
        verify(maintenanceRepository, atLeast(1)).findById(maintenanceId);
        verify(maintenanceRepository, atLeast(1)).save(any(Maintenance.class));
    }

    @Test
    void testBuildMaintenanceResponseWithNullValues() {
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").model("Camry").year(2020).build();
        Maintenance maintenance = Maintenance.builder().maintenanceId(1L).car(car).maintenanceType(null).description(null).assignedTo(null).vehicle("Toyota Camry (2020)").status(null).scheduledDate(null).cost(null).notes(null).build();
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        CreateMaintenanceRequest request = new CreateMaintenanceRequest(1L, MaintenanceType.OIL_CHANGE, "Oil change description", "John Doe", LocalDate.now().plusDays(1), new BigDecimal("100.00"), "Test notes");
        when(carService.getCarById(1L, securityUser)).thenReturn(car);
        MaintenanceResponse result = maintenanceService.scheduleMaintenance(request, securityUser);
        assertThat(result, is(notNullValue()));
    }
}
