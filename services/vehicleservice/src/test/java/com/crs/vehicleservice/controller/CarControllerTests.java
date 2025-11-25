package com.crs.vehicleservice.controller;

import com.crs.vehicleservice.dto.*;
import com.crs.vehicleservice.entity.Car;
import com.crs.vehicleservice.enums.CarCategory;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.enums.FuelType;
import com.crs.vehicleservice.enums.Transmission;
import com.crs.vehicleservice.security.SecurityUser;
import com.crs.vehicleservice.service.CarService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CarControllerTests {

    @Mock
    private CarService carService;

    private CarController carController;

    private SecurityUser securityUser;

    private Pageable pageable;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        carController = new CarController(carService);
        Collection<SimpleGrantedAuthority> authorities = Collections.singleton(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        securityUser = new SecurityUser(1L, "test@example.com",null, authorities);
        pageable = mock(Pageable.class);
    }

    @Test
    void testGetAllCars() {
        CarResponse carResponse = CarResponse.builder().carId(1L).brand("Toyota").model("Camry").year(2023).color("Blue").dailyRate(BigDecimal.valueOf(50.0)).build();
        List<CarResponse> carResponses = List.of(carResponse);
        Page<CarResponse> expectedPage = new PageImpl<>(carResponses);
        when(carService.getAllCars(pageable)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.getAllCars(pageable);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).getAllCars(pageable);
    }

    @Test
    void testGetAllCarsInFleet() {
        Car car = Car.builder().carId(1L).brand("Honda").model("Civic").year(2022).color("Red").dailyRate(BigDecimal.valueOf(45.0)).createdAt(LocalDateTime.now()).build();
        List<Car> cars = List.of(car);
        Page<Car> expectedPage = new PageImpl<>(cars);
        when(carService.getAllCarsInFleet(pageable, securityUser)).thenReturn(expectedPage);
        Page<Car> result = carController.getAllCarsInFleet(pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).getAllCarsInFleet(pageable, securityUser);
    }

    @Test
    void testGetById() {
        Long carId = 1L;
        Car expectedCar = Car.builder().carId(carId).brand("Ford").model("Focus").year(2021).color("White").dailyRate(BigDecimal.valueOf(40.0)).createdAt(LocalDateTime.now()).build();
        when(carService.getCarById(carId, securityUser)).thenReturn(expectedCar);
        Car result = carController.getById(carId, securityUser);
        assertThat(result, is(sameInstance(expectedCar)));
        verify(carService, atLeast(1)).getCarById(carId, securityUser);
    }

    @Test
    void testRegisterVehicle() {
        MultipartFile[] images = { mock(MultipartFile.class) };
        CreateCarRequest createCarRequest = CreateCarRequest.builder().brand("Nissan").model("Altima").year(2023).color("Black").dailyRate(BigDecimal.valueOf(55.0)).images(images).build();
        CarResponse expectedResponse = CarResponse.builder().carId(1L).brand("Nissan").model("Altima").year(2023).color("Black").dailyRate(BigDecimal.valueOf(55.0)).build();
        when(carService.registerVehicle(createCarRequest, securityUser)).thenReturn(expectedResponse);
        CarResponse result = carController.registerVehicle(createCarRequest, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).registerVehicle(createCarRequest, securityUser);
    }

    @Test
    void testFindCarByCriteria() {
        SearchCriteria searchCriteria = SearchCriteria.builder().brand(List.of("Toyota", "Honda")).fuelType(List.of("PETROL")).build();
        CarResponse carResponse = CarResponse.builder().carId(1L).brand("Toyota").model("Corolla").year(2022).color("Silver").dailyRate(BigDecimal.valueOf(35.0)).build();
        List<CarResponse> carResponses = List.of(carResponse);
        Page<CarResponse> expectedPage = new PageImpl<>(carResponses);
        when(carService.findByCriteria(searchCriteria, pageable, securityUser)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.findCarByCriteria(searchCriteria, pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).findByCriteria(searchCriteria, pageable, securityUser);
    }

    @Test
    void testUpdateCar() {
        Long carId = 1L;
        CarUpdateRequest updateRequest = CarUpdateRequest.builder().brand("BMW").model("X3").year(2023).color("Blue").dailyRate(BigDecimal.valueOf(80.0)).build();
        CarResponse expectedResponse = CarResponse.builder().carId(carId).brand("BMW").model("X3").year(2023).color("Blue").dailyRate(BigDecimal.valueOf(80.0)).build();
        when(carService.updateCar(carId, updateRequest, securityUser)).thenReturn(expectedResponse);
        CarResponse result = carController.updateCar(carId, updateRequest, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).updateCar(carId, updateRequest, securityUser);
    }

    @Test
    void testFindCarByStatus() {
        CarStatus status = CarStatus.AVAILABLE;
        CarResponse carResponse = CarResponse.builder().carId(1L).brand("Audi").model("A4").year(2022).color("Gray").dailyRate(BigDecimal.valueOf(70.0)).build();
        List<CarResponse> carResponses = List.of(carResponse);
        Page<CarResponse> expectedPage = new PageImpl<>(carResponses);
        when(carService.getCarByStatus(status, pageable, securityUser)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.findCarByStatus(status, pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).getCarByStatus(status, pageable, securityUser);
    }

    @Test
    void testExportCarsToCsv() {
        HttpServletResponse response = mock(HttpServletResponse.class);
        InputStream inputStream = new ByteArrayInputStream("csv data".getBytes());
        InputStreamResource inputStreamResource = new InputStreamResource(inputStream);
        ResponseEntity<InputStreamResource> expectedResponse = ResponseEntity.ok(inputStreamResource);
        when(carService.exportCarsToCsv(response, securityUser)).thenReturn(expectedResponse);
        ResponseEntity<InputStreamResource> result = carController.exportCarsToCsv(response, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).exportCarsToCsv(response, securityUser);
    }

    @Test
    void testFindCarMaintenance() {
        Long carId = 1L;
        MaintenanceResponse maintenanceResponse = mock(MaintenanceResponse.class);
        List<MaintenanceResponse> maintenanceResponses = List.of(maintenanceResponse);
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(maintenanceResponses);
        when(carService.getUpcomingMaintenanceForCar(carId, pageable, securityUser)).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = carController.findCarMaintenance(carId, pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).getUpcomingMaintenanceForCar(carId, pageable, securityUser);
    }

    @Test
    void testAddCarImages() {
        Long carId = 1L;
        MultipartFile[] images = { mock(MultipartFile.class) };
        AddCarImagesRequest request = new AddCarImagesRequest(images);
        GenericResponse expectedResponse = GenericResponse.builder().message("Images added successfully").build();
        when(carService.addCarImages(carId, request, securityUser)).thenReturn(expectedResponse);
        GenericResponse result = carController.addCarImages(carId, request, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).addCarImages(carId, request, securityUser);
    }

    @Test
    void testDeleteCarImages() {
        Long carId = 1L;
        List<String> imageUrls = List.of("image1.jpg", "image2.jpg");
        DeleteImageRequest request = new DeleteImageRequest(imageUrls);
        GenericResponse expectedResponse = GenericResponse.builder().message("Images deleted successfully").build();
        when(carService.deleteCarImages(carId, request, securityUser)).thenReturn(expectedResponse);
        GenericResponse result = carController.deleteCarImages(carId, request, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).deleteCarImages(carId, request, securityUser);
    }

    @Test
    void testGetAllCarsWithEmptyResult() {
        Page<CarResponse> emptyPage = new PageImpl<>(new ArrayList<>());
        when(carService.getAllCars(pageable)).thenReturn(emptyPage);
        Page<CarResponse> result = carController.getAllCars(pageable);
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        verify(carService, atLeast(1)).getAllCars(pageable);
    }

    @Test
    void testGetAllCarsInFleetWithEmptyResult() {
        Page<Car> emptyPage = new PageImpl<>(new ArrayList<>());
        when(carService.getAllCarsInFleet(pageable, securityUser)).thenReturn(emptyPage);
        Page<Car> result = carController.getAllCarsInFleet(pageable, securityUser);
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        verify(carService, atLeast(1)).getAllCarsInFleet(pageable, securityUser);
    }

    @Test
    void testFindCarByStatusWithMultipleStatuses() {
        CarStatus status = CarStatus.RENTED;
        CarResponse carResponse1 = CarResponse.builder().carId(1L).brand("Mercedes").model("C-Class").year(2023).color("Black").dailyRate(BigDecimal.valueOf(90.0)).build();
        CarResponse carResponse2 = CarResponse.builder().carId(2L).brand("BMW").model("3-Series").year(2022).color("White").dailyRate(BigDecimal.valueOf(85.0)).build();
        List<CarResponse> carResponses = List.of(carResponse1, carResponse2);
        Page<CarResponse> expectedPage = new PageImpl<>(carResponses);
        when(carService.getCarByStatus(status, pageable, securityUser)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.findCarByStatus(status, pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        assertEquals(2, result.getContent().size());
        verify(carService, atLeast(1)).getCarByStatus(status, pageable, securityUser);
    }

    @Test
    void testFindCarByStatusUnavailable() {
        CarStatus status = CarStatus.UNAVAILABLE;
        CarResponse carResponse = CarResponse.builder().carId(1L).brand("Volkswagen").model("Golf").year(2021).color("Red").dailyRate(BigDecimal.valueOf(42.0)).build();
        List<CarResponse> carResponses = List.of(carResponse);
        Page<CarResponse> expectedPage = new PageImpl<>(carResponses);
        when(carService.getCarByStatus(status, pageable, securityUser)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.findCarByStatus(status, pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).getCarByStatus(status, pageable, securityUser);
    }

    @Test
    void testFindCarByStatusInMaintenance() {
        CarStatus status = CarStatus.IN_MAINTENANCE;
        CarResponse carResponse = CarResponse.builder().carId(1L).brand("Hyundai").model("Elantra").year(2022).color("Blue").dailyRate(BigDecimal.valueOf(38.0)).build();
        List<CarResponse> carResponses = List.of(carResponse);
        Page<CarResponse> expectedPage = new PageImpl<>(carResponses);
        when(carService.getCarByStatus(status, pageable, securityUser)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.findCarByStatus(status, pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).getCarByStatus(status, pageable, securityUser);
    }

    @Test
    void testFindCarMaintenanceWithMultipleItems() {
        Long carId = 1L;
        MaintenanceResponse maintenance1 = mock(MaintenanceResponse.class);
        MaintenanceResponse maintenance2 = mock(MaintenanceResponse.class);
        List<MaintenanceResponse> maintenanceResponses = List.of(maintenance1, maintenance2);
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(maintenanceResponses);
        when(carService.getUpcomingMaintenanceForCar(carId, pageable, securityUser)).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = carController.findCarMaintenance(carId, pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        assertEquals(2, result.getContent().size());
        verify(carService, atLeast(1)).getUpcomingMaintenanceForCar(carId, pageable, securityUser);
    }

    @Test
    void testRegisterVehicleWithFeatures() {
        List<String> features = List.of("GPS", "Air Conditioning", "Bluetooth");
        MultipartFile[] images = { mock(MultipartFile.class), mock(MultipartFile.class) };
        CreateCarRequest createCarRequest = CreateCarRequest.builder().brand("Mazda").model("CX-5").year(2023).color("Red").dailyRate(BigDecimal.valueOf(65.0)).features(features).images(images).build();
        CarResponse expectedResponse = CarResponse.builder().carId(1L).brand("Mazda").model("CX-5").year(2023).color("Red").dailyRate(BigDecimal.valueOf(65.0)).features(features).build();
        when(carService.registerVehicle(createCarRequest, securityUser)).thenReturn(expectedResponse);
        CarResponse result = carController.registerVehicle(createCarRequest, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).registerVehicle(createCarRequest, securityUser);
    }

    @Test
    void testAddCarImagesWithMultipleImages() {
        Long carId = 2L;
        MultipartFile[] images = { mock(MultipartFile.class), mock(MultipartFile.class), mock(MultipartFile.class) };
        AddCarImagesRequest request = new AddCarImagesRequest(images);
        GenericResponse expectedResponse = GenericResponse.builder().message("Multiple images added successfully").build();
        when(carService.addCarImages(carId, request, securityUser)).thenReturn(expectedResponse);
        GenericResponse result = carController.addCarImages(carId, request, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).addCarImages(carId, request, securityUser);
    }

    @Test
    void testDeleteCarImagesWithMultipleUrls() {
        Long carId = 3L;
        List<String> imageUrls = List.of("image1.jpg", "image2.jpg", "image3.jpg", "image4.jpg");
        DeleteImageRequest request = new DeleteImageRequest(imageUrls);
        GenericResponse expectedResponse = GenericResponse.builder().message("Multiple images deleted successfully").build();
        when(carService.deleteCarImages(carId, request, securityUser)).thenReturn(expectedResponse);
        GenericResponse result = carController.deleteCarImages(carId, request, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).deleteCarImages(carId, request, securityUser);
    }

    @Test
    void testFindCarByCriteriaWithComplexSearch() {
        SearchCriteria searchCriteria = SearchCriteria.builder().brand(List.of("Toyota", "Honda", "Nissan")).fuelType(List.of("PETROL", "DIESEL")).category(List.of("SEDAN", "SUV")).year(List.of(2022, 2023)).build();
        CarResponse carResponse1 = CarResponse.builder().carId(1L).brand("Toyota").model("Camry").year(2022).color("Blue").dailyRate(BigDecimal.valueOf(50.0)).build();
        CarResponse carResponse2 = CarResponse.builder().carId(2L).brand("Honda").model("CR-V").year(2023).color("White").dailyRate(BigDecimal.valueOf(60.0)).build();
        List<CarResponse> carResponses = List.of(carResponse1, carResponse2);
        Page<CarResponse> expectedPage = new PageImpl<>(carResponses);
        when(carService.findByCriteria(searchCriteria, pageable, securityUser)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.findCarByCriteria(searchCriteria, pageable, securityUser);
        assertThat(result, is(sameInstance(expectedPage)));
        assertEquals(2, result.getContent().size());
        verify(carService, atLeast(1)).findByCriteria(searchCriteria, pageable, securityUser);
    }

    @Test
    void testUpdateCarWithAllFields() {
        Long carId = 5L;
        CarUpdateRequest updateRequest = CarUpdateRequest.builder().brand("Lexus").model("ES").year(2023).color("Silver").dailyRate(BigDecimal.valueOf(95.0)).mileage(15000.0).locationName("Downtown").engine("2.5L V6").features(List.of("Premium Sound", "Heated Seats", "Sunroof")).status(CarStatus.AVAILABLE).build();
        CarResponse expectedResponse = CarResponse.builder().carId(carId).brand("Lexus").model("ES").year(2023).color("Silver").dailyRate(BigDecimal.valueOf(95.0)).locationName("Downtown").features(List.of("Premium Sound", "Heated Seats", "Sunroof")).build();
        when(carService.updateCar(carId, updateRequest, securityUser)).thenReturn(expectedResponse);
        CarResponse result = carController.updateCar(carId, updateRequest, securityUser);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).updateCar(carId, updateRequest, securityUser);
    }
    @Test
    void testGetCompanyCarsForAdmin() {
        Page<CarResponse> expectedPage = new PageImpl<>(List.of(CarResponse.builder().carId(1L).brand("Toyota").model("Camry").year(2023).color("Blue").dailyRate(BigDecimal.valueOf(50.0)).build()));
        when(carService.getCompanyCarsForAdmin(securityUser, pageable)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.getCompanyCarsForAdmin(securityUser, pageable);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).getCompanyCarsForAdmin(securityUser, pageable);
    }

    @Test
    void testGetCompanyCarsForAdminEmpty() {
        Page<CarResponse> emptyPage = new PageImpl<>(new ArrayList<>());
        when(carService.getCompanyCarsForAdmin(securityUser, pageable)).thenReturn(emptyPage);
        Page<CarResponse> result = carController.getCompanyCarsForAdmin(securityUser, pageable);
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        verify(carService, atLeast(1)).getCompanyCarsForAdmin(securityUser, pageable);
    }

    @Test
    void testGetCompanyCars() {
        Long companyId = 1L;
        Page<CarResponse> expectedPage = new PageImpl<>(List.of(CarResponse.builder().carId(1L).brand("Honda").model("Civic").year(2022).color("Red").dailyRate(BigDecimal.valueOf(45.0)).build()));
        when(carService.getCompanyCars(companyId, pageable)).thenReturn(expectedPage);
        Page<CarResponse> result = carController.getCompanyCars(companyId, pageable);
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).getCompanyCars(companyId, pageable);
    }

    @Test
    void testGetCompanyCarsEmpty() {
        Long companyId = 1L;
        Page<CarResponse> emptyPage = new PageImpl<>(new ArrayList<>());
        when(carService.getCompanyCars(companyId, pageable)).thenReturn(emptyPage);
        Page<CarResponse> result = carController.getCompanyCars(companyId, pageable);
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        verify(carService, atLeast(1)).getCompanyCars(companyId, pageable);
    }

    @Test
    void testFindCompaniesByCriteriaReturnsMatchingCompanies() {
        SearchCriteria searchCriteria = SearchCriteria.builder()
                .brand(List.of("Toyota", "Honda"))
                .fuelType(List.of("PETROL"))
                .build();
        Pageable pageRequest = PageRequest.of(0, 10, Sort.by("name"));
        CompanyPublicDetailsDTO companyDetails = CompanyPublicDetailsDTO.builder()
                .companyId(1L)
                .name("Test Company")
                .logoUrl("logo.png")
                .contactInfo("contact")
                .latitude(1.0)
                .longitude(2.0)
                .rentalRequirements(new HashMap<>())
                .insuranceAndCoverage(new HashMap<>())
                .fuelPolicy(new HashMap<>())
                .additionalFees(new HashMap<>())
                .cancellationPolicy(new HashMap<>())
                .operatingHours(new HashMap<>())
                .taxRate(BigDecimal.valueOf(10.0))
                .startPrice(BigDecimal.valueOf(100.0))
                .build();
        Page<CompanyPublicDetailsDTO> expectedPage = new PageImpl<>(List.of(companyDetails), pageRequest, 1);
        when(carService.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser)).thenReturn(expectedPage);
        Page<CompanyPublicDetailsDTO> result = carController.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser);
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).findCompaniesByCriteria(searchCriteria, pageRequest, securityUser);
    }

    @Test
    void testFindCompaniesByCriteriaReturnsEmptyPage() {
        SearchCriteria searchCriteria = SearchCriteria.builder()
                .brand(List.of("Ferrari"))
                .fuelType(List.of("ELECTRIC"))
                .build();
        Pageable pageRequest = PageRequest.of(0, 10, Sort.by("name"));
        Page<CompanyPublicDetailsDTO> emptyPage = new PageImpl<>(Collections.emptyList(), pageRequest, 0);
        when(carService.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser)).thenReturn(emptyPage);
        Page<CompanyPublicDetailsDTO> result = carController.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser);
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());
        verify(carService, atLeast(1)).findCompaniesByCriteria(searchCriteria, pageRequest, securityUser);
    }

    @Test
    void testFindCompaniesByCriteriaWithComplexCriteria() {
        SearchCriteria searchCriteria = SearchCriteria.builder()
                .brand(List.of("Toyota", "Honda", "Nissan"))
                .fuelType(List.of("PETROL", "DIESEL"))
                .category(List.of("SEDAN", "SUV"))
                .year(List.of(2022, 2023))
                .build();
        Pageable pageRequest = PageRequest.of(0, 10, Sort.by("name"));
        CompanyPublicDetailsDTO companyDetails1 = CompanyPublicDetailsDTO.builder()
                .companyId(1L)
                .name("Test Company 1")
                .logoUrl("logo1.png")
                .contactInfo("contact1")
                .latitude(1.0)
                .longitude(2.0)
                .rentalRequirements(new HashMap<>())
                .insuranceAndCoverage(new HashMap<>())
                .fuelPolicy(new HashMap<>())
                .additionalFees(new HashMap<>())
                .cancellationPolicy(new HashMap<>())
                .operatingHours(new HashMap<>())
                .taxRate(BigDecimal.valueOf(10.0))
                .startPrice(BigDecimal.valueOf(100.0))
                .build();
        CompanyPublicDetailsDTO companyDetails2 = CompanyPublicDetailsDTO.builder()
                .companyId(2L)
                .name("Test Company 2")
                .logoUrl("logo2.png")
                .contactInfo("contact2")
                .latitude(3.0)
                .longitude(4.0)
                .rentalRequirements(new HashMap<>())
                .insuranceAndCoverage(new HashMap<>())
                .fuelPolicy(new HashMap<>())
                .additionalFees(new HashMap<>())
                .cancellationPolicy(new HashMap<>())
                .operatingHours(new HashMap<>())
                .taxRate(BigDecimal.valueOf(12.0))
                .startPrice(BigDecimal.valueOf(120.0))
                .build();
        Page<CompanyPublicDetailsDTO> expectedPage = new PageImpl<>(List.of(companyDetails1, companyDetails2), pageRequest, 2);
        when(carService.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser)).thenReturn(expectedPage);
        Page<CompanyPublicDetailsDTO> result = carController.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser);
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertThat(result, is(sameInstance(expectedPage)));
        verify(carService, atLeast(1)).findCompaniesByCriteria(searchCriteria, pageRequest, securityUser);
    }

    @Test
    void testRegisterVehicleAdminSuccess() {
        MultipartFile[] images = { mock(MultipartFile.class) };
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Toyota", 1L, 2023, "Camry", "Blue", "ABC123", 10000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC,
                BigDecimal.valueOf(50.0), "2.5L V4", images, List.of("GPS", "Bluetooth")
        );
        Collection<SimpleGrantedAuthority> authorities = Collections.singleton(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN"));
        SecurityUser adminUser = new SecurityUser(1L, "admin@example.com", null, authorities);
        CarResponse expectedResponse = CarResponse.builder()
                .carId(1L)
                .brand("Toyota")
                .model("Camry")
                .year(2023)
                .color("Blue")
                .dailyRate(BigDecimal.valueOf(50.0))
                .build();
        when(carService.registerVehicleAdmin(request, adminUser)).thenReturn(expectedResponse);

        CarResponse result = carController.registerVehicleAdmin(request, adminUser);

        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).registerVehicleAdmin(request, adminUser);
    }

    @Test
    void testRegisterVehicleAdminWithNoImages() {
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Honda", 1L, 2022, "Civic", "Red", "XYZ789", 15000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.MANUAL,
                BigDecimal.valueOf(45.0), "2.0L V4", null, List.of("Air Conditioning")
        );
        Collection<SimpleGrantedAuthority> authorities = Collections.singleton(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN"));
        SecurityUser adminUser = new SecurityUser(1L, "admin@example.com", null, authorities);
        CarResponse expectedResponse = CarResponse.builder()
                .carId(2L)
                .brand("Honda")
                .model("Civic")
                .year(2022)
                .color("Red")
                .dailyRate(BigDecimal.valueOf(45.0))
                .build();
        when(carService.registerVehicleAdmin(request, adminUser)).thenReturn(expectedResponse);

        CarResponse result = carController.registerVehicleAdmin(request, adminUser);

        assertThat(result, is(sameInstance(expectedResponse)));
        verify(carService, atLeast(1)).registerVehicleAdmin(request, adminUser);
    }

    @Test
    void testRegisterVehicleAdminWithInvalidData() {
        MultipartFile[] images = { mock(MultipartFile.class) };
        AdminCreateCarRequest invalidRequest = new AdminCreateCarRequest(
                0, "", null, 0, "", "", "", -1.0, // Invalid fields
                null, null, null, null, "", images, null
        );
        Collection<SimpleGrantedAuthority> authorities = Collections.singleton(new SimpleGrantedAuthority("ROLE_BUSINESSADMIN"));
        SecurityUser adminUser = new SecurityUser(1L, "admin@example.com", null, authorities);

        when(carService.registerVehicleAdmin(invalidRequest, adminUser)).thenThrow(new IllegalArgumentException("Invalid car data"));
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                carController.registerVehicleAdmin(invalidRequest, adminUser));
        assertEquals("Invalid car data", exception.getMessage());
        verify(carService, atLeast(1)).registerVehicleAdmin(invalidRequest, adminUser);
    }

    @Test
    void testRegisterVehicleAdminUnauthorized() {
        MultipartFile[] images = { mock(MultipartFile.class) };
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Nissan", 1L, 2023, "Altima", "Black", "DEF456", 12000.0,
                FuelType.DIESEL, CarCategory.SUV, Transmission.AUTOMATIC,
                BigDecimal.valueOf(60.0), "3.0L V6", images, List.of("Sunroof")
        );
        Collection<SimpleGrantedAuthority> authorities = Collections.singleton(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        SecurityUser nonAdminUser = new SecurityUser(1L, "customer@example.com", null, authorities);


        when(carService.registerVehicleAdmin(request, nonAdminUser)).thenThrow(new SecurityException("Access denied"));
        SecurityException exception = assertThrows(SecurityException.class, () ->
                carController.registerVehicleAdmin(request, nonAdminUser));
        assertEquals("Access denied", exception.getMessage());
        verify(carService, atLeast(1)).registerVehicleAdmin(request, nonAdminUser);
    }
}
