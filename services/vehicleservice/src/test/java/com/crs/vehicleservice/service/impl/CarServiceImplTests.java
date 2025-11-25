package com.crs.vehicleservice.service.impl;

import com.crs.vehicleservice.dto.*;
import com.crs.vehicleservice.entity.Car;
import com.crs.vehicleservice.enums.CarCategory;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.enums.FuelType;
import com.crs.vehicleservice.enums.Transmission;
import com.crs.vehicleservice.exception.InternalServerErrorException;
import com.crs.vehicleservice.exception.NotFoundException;
import com.crs.vehicleservice.exception.UnauthorizedException;
import com.crs.vehicleservice.exception.WebClientCallException;
import com.crs.vehicleservice.repository.CarRepository;
import com.crs.vehicleservice.repository.MaintenanceRepository;
import com.crs.vehicleservice.security.SecurityUser;
import com.crs.vehicleservice.service.ImageService;
import com.crs.vehicleservice.util.Specifications;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.InputStreamResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;

import static java.util.Collections.emptyList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Timeout(10)
class CarServiceImplTests {

    @Mock
    private CarRepository carRepository;

    @Mock
    private ImageService imageService;

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Mock
    private WebClient reviewServicewebClient;

    @Mock
    private WebClient userManagementWebClient;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private Pageable pageable;

    @Mock
    private Mono<RatingResponse> ratingMono;

    private CarServiceImpl carService;
    
    private SecurityUser securityUser;

    @BeforeEach
    void setUp() {
        securityUser = new SecurityUser(1L, "test@example.com", 1L, new ArrayList<>());

        MockitoAnnotations.openMocks(this);
        carService = new CarServiceImpl(carRepository, imageService, maintenanceRepository, reviewServicewebClient, userManagementWebClient);
        RatingResponse ratingResponse = new RatingResponse(4.5, 10);
        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(eq("/api/reviews/cars/{carId}/ratings"), anyLong())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(ratingMono);
        when(ratingMono.defaultIfEmpty(new RatingResponse(0.0, 0))).thenReturn(Mono.just(ratingResponse));
        when(ratingMono.block()).thenReturn(ratingResponse);
    }

    @Test
    void testGetAllCars() {
        Car testCar = createTestCar();
        Page<Car> carPage = new PageImpl<>(List.of(testCar));
        RatingResponse ratingResponse = new RatingResponse(4.5, 10);

        when(carRepository.findAllAvailableCars(pageable)).thenReturn(carPage);

        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", testCar.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        Page<CarResponse> result = carService.getAllCars(pageable);

        assertThat(result.getContent().size(), is(1));
        CarResponse response = result.getContent().getFirst();
        assertThat(response.carId(), is(testCar.getCarId()));
        assertThat(response.brand(), is(testCar.getBrand()));
        assertThat(response.averageRating(), is(4.5));
        assertThat(response.reviewCount(), is(10));
        verify(carRepository).findAllAvailableCars(pageable);
    }

    @Test
    void testGetAllCarsInFleet() {
        Car car = createTestCar();
        Page<Car> expectedPage = new PageImpl<>(List.of(car));
        when(carRepository.findCarsByOutletId(1L, pageable)).thenReturn(expectedPage);
        Page<Car> result = carService.getAllCarsInFleet(pageable, securityUser);
        assertThat(result, is(equalTo(expectedPage)));
        verify(carRepository).findCarsByOutletId(1L, pageable);
    }

    @Test
    void testGetCarByIdSuccess() {
        Long carId = 1L;
        Car car = createTestCar();
        when(carRepository.findCarByCarId(carId)).thenReturn(Optional.of(car));
        Car result = carService.getCarById(carId, securityUser);
        assertThat(result, is(equalTo(car)));
        verify(carRepository).findCarByCarId(carId);
    }

    @Test
    void testGetCarByIdNotFound() {
        Long carId = 1L;
        when(carRepository.findCarByCarId(carId)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> carService.getCarById(carId, securityUser));
        verify(carRepository).findCarByCarId(carId);
    }

    @Test
    void testGetCarByIdUnauthorized() {
        Long carId = 1L;
        SecurityUser securityUser2 = new SecurityUser(2L, "test@example.com", null, new ArrayList<>());
        Car car = createTestCar();
        when(carRepository.findCarByCarId(carId)).thenReturn(Optional.of(car));
        assertThrows(UnauthorizedException.class, () -> carService.getCarById(carId, securityUser2));
        verify(carRepository).findCarByCarId(carId);
    }

    @Test
    void testGetCarByIdWithNullOutletId() {
        Long carId = 1L;
        SecurityUser securityUser2 = new SecurityUser(null, "test@example.com",null, new ArrayList<>());
        Car car = createTestCar();
        when(carRepository.findCarByCarId(carId)).thenReturn(Optional.of(car));
        Car result = carService.getCarById(carId, securityUser2);
        assertThat(result, is(equalTo(car)));
        verify(carRepository).findCarByCarId(carId);
    }

    @Test
    void testRegisterVehicleSuccess() throws IOException {
        MultipartFile[] images = { mock(MultipartFile.class) };
        CreateCarRequest request = new CreateCarRequest(
                3, "Toyota", 2023, "Camry", "Red", "ABC123", 10000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC,
                new BigDecimal("50.00"), "V6", images, List.of("Features")
        );
        List<String> imageUrls = List.of("image1.jpg");
        Car savedCar = createTestCar();
        RatingResponse ratingResponse = new RatingResponse(4.5, 10);

        when(imageService.uploadImage(images)).thenReturn(imageUrls);
        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/outlets/{outletId}/location", securityUser.outletId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("Location"));
        when(carRepository.save(any(Car.class))).thenReturn(savedCar);
        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", savedCar.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        CarResponse result = carService.registerVehicle(request, securityUser);

        assertNotNull(result);
        assertThat(result.carId(), is(savedCar.getCarId()));
        assertThat(result.brand(), is("Toyota"));
        assertThat(result.model(), is("Camry"));
        assertThat(result.images(), is(imageUrls));
        assertThat(result.averageRating(), is(4.5));
        assertThat(result.reviewCount(), is(10));
        verify(imageService).uploadImage(images);
        verify(userManagementWebClient).get();
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void testRegisterVehicleIOException() throws IOException {
        MultipartFile[] images = { mock(MultipartFile.class) };
        CreateCarRequest request = new CreateCarRequest(4, "Toyota", 2023, "Camry", "Red", "ABC123", 10000.0, FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC, new BigDecimal("50.00"), "V6", images, List.of("Features"));
        when(imageService.uploadImage(images)).thenThrow(new IOException("Upload failed"));
        assertThrows(InternalServerErrorException.class, () -> carService.registerVehicle(request, securityUser));
        verify(imageService).uploadImage(images);
    }

    @Test
    void testRegisterVehicleDataAccessException() throws IOException {
        MultipartFile[] images = { mock(MultipartFile.class) };
        CreateCarRequest request = new CreateCarRequest(3, "Toyota", 2023, "Camry", "Red", "ABC123", 10000.0, FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC, new BigDecimal("50.00"), "V6", images, List.of("Features"));
        List<String> imageUrls = List.of("image1.jpg");

        when(imageService.uploadImage(images)).thenReturn(imageUrls);
        when(carRepository.save(any(Car.class))).thenThrow(new DataAccessException("Database error") {});

        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/outlets/{outletId}/location", securityUser.outletId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("Location"));

        assertThrows(InternalServerErrorException.class, () -> carService.registerVehicle(request, securityUser));
        verify(imageService).uploadImage(images);
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void testFindByCriteria() {
        SearchCriteria searchCriteria = mock(SearchCriteria.class);
        Car car = createTestCar();
        Page<Car> carPage = new PageImpl<>(List.of(car));
        Pageable pageRequest = PageRequest.of(0, 10);

        RatingResponse ratingResponse = new RatingResponse(4.5, 10);

        requestHeadersUriSpec = mock(WebClient.RequestHeadersUriSpec.class);
        requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec1 = mock(WebClient.ResponseSpec.class);
        ratingMono = Mono.just(ratingResponse);

        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", car.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec1);
        when(responseSpec1.bodyToMono(RatingResponse.class)).thenReturn(ratingMono);

        when(carRepository.findAll(any(Specification.class), eq(pageRequest))).thenReturn(carPage);

        Page<CarResponse> result = carService.findByCriteria(searchCriteria, pageRequest, securityUser);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(carRepository).findAll(any(Specification.class), eq(pageRequest));

        assertEquals(4.5, result.getContent().getFirst().averageRating(), 0.01);
        assertEquals(10, result.getContent().getFirst().reviewCount());
    }

    @Test
    void testCategorizeWithNullCriteria() {
        Car car = createTestCar();
        Page<Car> carPage = new PageImpl<>(List.of(car));

        RatingResponse ratingResponse = new RatingResponse(4.5, 10);
        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", car.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(ratingMono);
        when(ratingMono.block()).thenReturn(ratingResponse);

        when(carRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(carPage);

        Page<CarResponse> result = carService.findByCriteria(null, pageable, securityUser);

        assertNotNull(result);
        verify(carRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void testCategorizeWithCriteria() {
        try (MockedStatic<Specifications> mockedSpecs = mockStatic(Specifications.class)) {
            SearchCriteria searchCriteria = SearchCriteria.builder()
                    .fuelType(List.of("PETROL"))
                    .dailyRate(List.of(50.0))
                    .category(List.of("SEDAN"))
                    .features(List.of("GPS"))
                    .transmission(List.of("AUTOMATIC"))
                    .model(List.of("Camry"))
                    .year(List.of(2023))
                    .engine(List.of("V6"))
                    .brand(List.of("Toyota"))
                    .status(List.of("AVAILABLE"))
                    .locationName(List.of("Location"))
                    .build();

            Car car = createTestCar();
            Page<Car> carPage = new PageImpl<>(List.of(car));

            mockedSpecs.when(() -> Specifications.hasCategory(eq(List.of("SEDAN")))).thenReturn(mock(Specification.class));
            mockedSpecs.when(() -> Specifications.hasModel(eq(List.of("Camry")))).thenReturn(mock(Specification.class));
            mockedSpecs.when(() -> Specifications.hasEngine(eq(List.of("V6")))).thenReturn(mock(Specification.class));
            mockedSpecs.when(() -> Specifications.hasFeatures(eq(List.of("GPS")))).thenReturn(mock(Specification.class));
            mockedSpecs.when(() -> Specifications.hasBrand(eq(List.of("Toyota")))).thenReturn(mock(Specification.class));
            mockedSpecs.when(() -> Specifications.hasLocation(eq(List.of("Location")))).thenReturn(mock(Specification.class));
            mockedSpecs.when(() -> Specifications.hasFuelType(eq(List.of("PETROL")))).thenReturn(mock(Specification.class));
            mockedSpecs.when(() -> Specifications.hasTransmission(eq(List.of("AUTOMATIC")))).thenReturn(mock(Specification.class));
            mockedSpecs.when(() -> Specifications.hasStatus(eq(List.of("AVAILABLE")))).thenReturn(mock(Specification.class));

            when(carRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(carPage);

            Page<CarResponse> result = carService.findByCriteria(searchCriteria, pageable, securityUser);

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            verify(carRepository).findAll(any(Specification.class), eq(pageable));
            assertEquals(4.5, result.getContent().getFirst().averageRating(), 0.01);
            assertEquals(10, result.getContent().getFirst().reviewCount());
        }
    }


    @Test
    void testUpdateCarSuccess() {
        Long carId = 1L;
        CarUpdateRequest request = new CarUpdateRequest(1L, "Honda", 2022, "Civic", "Blue", "XYZ789", 15000.0, FuelType.HYBRID, CarCategory.HATCHBACK, Transmission.MANUAL, new BigDecimal("40.00"), "New Location", "V4", List.of("New Features"), CarStatus.AVAILABLE);
        Car car = createTestCar();
        Car updatedCar = createTestCar();

        RatingResponse ratingResponse = new RatingResponse(4.5, 10);
        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", car.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(ratingMono);
        when(ratingMono.block()).thenReturn(ratingResponse);

        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(carRepository.save(any(Car.class))).thenReturn(updatedCar);

        CarResponse result = carService.updateCar(carId, request, securityUser);

        assertNotNull(result);
        verify(carRepository).findById(carId);
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void testUpdateCarNotFound() {
        Long carId = 1L;
        CarUpdateRequest request = mock(CarUpdateRequest.class);
        when(carRepository.findById(carId)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> carService.updateCar(carId, request, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testUpdateCarUnauthorized() {
        Long carId = 1L;
        CarUpdateRequest request = mock(CarUpdateRequest.class);
        SecurityUser securityUser2 = new SecurityUser(2L, "test@example.com",null, new ArrayList<>());
        Car car = createTestCar();
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(UnauthorizedException.class, () -> carService.updateCar(carId, request, securityUser2));
        verify(carRepository).findById(carId);
    }

    @Test
    void testUpdateFieldWithNewValue() {
        List<String> currentValue = new ArrayList<>();
        List<String> newValue = List.of("new");
        CarServiceImpl.updateField(currentValue::addAll, currentValue, newValue);
        assertEquals(1, currentValue.size());
    }

    @Test
    void testUpdateFieldWithNullValue() {
        List<String> currentValue = new ArrayList<>();
        CarServiceImpl.updateField(currentValue::addAll, currentValue, null);
        assertEquals(0, currentValue.size());
    }

    @Test
    void testUpdateFieldWithSameValue() {
        String currentValue = "test";
        String newValue = "test";
        List<String> result = new ArrayList<>();
        CarServiceImpl.updateField(result::add, currentValue, newValue);
        assertEquals(0, result.size());
    }

    @Test
    void testGetCarByStatus() {
        CarStatus status = CarStatus.AVAILABLE;
        Car testCar = createTestCar();
        Page<Car> carPage = new PageImpl<>(List.of(testCar));
        RatingResponse ratingResponse = new RatingResponse(4.5, 10);

        when(carRepository.findByStatus(1L, status, pageable)).thenReturn(carPage);

        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", testCar.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        Page<CarResponse> result = carService.getCarByStatus(status, pageable, securityUser);

        assertThat(result.getContent().size(), is(1));
        CarResponse response = result.getContent().getFirst();
        assertThat(response.carId(), is(testCar.getCarId()));
        assertThat(response.averageRating(), is(4.5));
        assertThat(response.reviewCount(), is(10));
        verify(carRepository).findByStatus(1L, status, pageable);
    }

    @Test
    void testExportCarsToCsvSuccess() {
        HttpServletResponse response = mock(HttpServletResponse.class);
        Car car = createTestCar();
        Page<Car> carPage = new PageImpl<>(List.of(car));
        when(carRepository.findCarsByOutletId(eq(1L), any(Pageable.class))).thenReturn(carPage);
        ResponseEntity<InputStreamResource> result = carService.exportCarsToCsv(response, securityUser);
        assertNotNull(result);
        assertThat(result.getStatusCode().value(), is(equalTo(200)));
        verify(carRepository).findCarsByOutletId(eq(1L), any(Pageable.class));
    }

    @Test
    void testExportCarsToCsvException() {
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(carRepository.findCarsByOutletId(eq(1L), any(Pageable.class))).thenThrow(new RuntimeException("Database error"));
        assertThrows(InternalServerErrorException.class, () -> carService.exportCarsToCsv(response, securityUser));
        verify(carRepository).findCarsByOutletId(eq(1L), any(Pageable.class));
    }

    @Test
    void testGetUpcomingMaintenanceForCarSuccess() {
        Long carId = 1L;
        Car car = createTestCar();
        MaintenanceResponse maintenanceResponse = mock(MaintenanceResponse.class);
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(List.of(maintenanceResponse));
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(maintenanceRepository.findUpcomingMaintenanceDatesForCar(carId, pageable)).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = carService.getUpcomingMaintenanceForCar(carId, pageable, securityUser);
        assertThat(result, is(equalTo(expectedPage)));
        verify(carRepository).findById(carId);
        verify(maintenanceRepository).findUpcomingMaintenanceDatesForCar(carId, pageable);
    }

    @Test
    void testGetUpcomingMaintenanceForCarNotFound() {
        Long carId = 1L;
        when(carRepository.findById(carId)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> carService.getUpcomingMaintenanceForCar(carId, pageable, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testGetUpcomingMaintenanceForCarUnauthorized() {
        Long carId = 1L;
        SecurityUser securityUser2 = new SecurityUser(2L, "test@example.com",null, new ArrayList<>());
        Car car = createTestCar();
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(UnauthorizedException.class, () -> carService.getUpcomingMaintenanceForCar(carId, pageable, securityUser2));
        verify(carRepository).findById(carId);
    }

    @Test
    void testGetUpcomingMaintenanceForCarWithNullOutletId() {
        Long carId = 1L;
        SecurityUser securityUser2 = new SecurityUser(null, "test@example.com",null, new ArrayList<>());
        Car car = createTestCar();
        MaintenanceResponse maintenanceResponse = mock(MaintenanceResponse.class);
        Page<MaintenanceResponse> expectedPage = new PageImpl<>(List.of(maintenanceResponse));
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(maintenanceRepository.findUpcomingMaintenanceDatesForCar(carId, pageable)).thenReturn(expectedPage);
        Page<MaintenanceResponse> result = carService.getUpcomingMaintenanceForCar(carId, pageable, securityUser2);
        assertThat(result, is(equalTo(expectedPage)));
        verify(carRepository).findById(carId);
        verify(maintenanceRepository).findUpcomingMaintenanceDatesForCar(carId, pageable);
    }

    @Test
    void testAddCarImagesSuccess() throws IOException {
        Long carId = 1L;
        MultipartFile[] images = { mock(MultipartFile.class) };
        AddCarImagesRequest request = new AddCarImagesRequest(images);
        Car car = createTestCar();
        car.setImages(new ArrayList<>(List.of("existing.jpg")));
        List<String> newImageUrls = List.of("new.jpg");
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(imageService.uploadImage(images)).thenReturn(newImageUrls);
        when(carRepository.save(any(Car.class))).thenReturn(car);
        GenericResponse result = carService.addCarImages(carId, request, securityUser);
        assertNotNull(result);
        verify(carRepository).findById(carId);
        verify(imageService).uploadImage(images);
        verify(carRepository).save(car);
    }

    @Test
    void testAddCarImagesNotFound() {
        Long carId = 1L;
        AddCarImagesRequest request = mock(AddCarImagesRequest.class);
        when(carRepository.findById(carId)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> carService.addCarImages(carId, request, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testAddCarImagesUnauthorized() {
        Long carId = 1L;
        AddCarImagesRequest request = mock(AddCarImagesRequest.class);
        SecurityUser securityUser2 = new SecurityUser(2L, "test@example.com", null, new ArrayList<>());
        Car car = createTestCar();
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(UnauthorizedException.class, () -> carService.addCarImages(carId, request, securityUser2));
        verify(carRepository).findById(carId);
    }

    @Test
    void testAddCarImagesWithNullOutletId() throws IOException {
        Long carId = 1L;
        MultipartFile[] images = { mock(MultipartFile.class) };
        AddCarImagesRequest request = new AddCarImagesRequest(images);
        SecurityUser securityUser2 = new SecurityUser(null, "test@example.com",null, new ArrayList<>());
        Car car = createTestCar();
        List<String> newImageUrls = List.of("new.jpg");
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(imageService.uploadImage(images)).thenReturn(newImageUrls);
        when(carRepository.save(any(Car.class))).thenReturn(car);
        GenericResponse result = carService.addCarImages(carId, request, securityUser2);
        assertNotNull(result);
        verify(carRepository).findById(carId);
        verify(imageService).uploadImage(images);
        verify(carRepository).save(car);
    }

    @Test
    void testAddCarImagesIOException() throws IOException {
        Long carId = 1L;
        MultipartFile[] images = { mock(MultipartFile.class) };
        AddCarImagesRequest request = new AddCarImagesRequest(images);
        Car car = createTestCar();
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(imageService.uploadImage(images)).thenThrow(new IOException("Upload failed"));
        assertThrows(InternalServerErrorException.class, () -> carService.addCarImages(carId, request, securityUser));
        verify(carRepository).findById(carId);
        verify(imageService).uploadImage(images);
    }

    @Test
    void testAddCarImagesWithNullCurrentImages() throws IOException {
        Long carId = 1L;
        MultipartFile[] images = { mock(MultipartFile.class) };
        AddCarImagesRequest request = new AddCarImagesRequest(images);
        Car car = createTestCar();
        car.setImages(null);
        List<String> newImageUrls = List.of("new.jpg");
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(imageService.uploadImage(images)).thenReturn(newImageUrls);
        when(carRepository.save(any(Car.class))).thenReturn(car);
        GenericResponse result = carService.addCarImages(carId, request, securityUser);
        assertNotNull(result);
        verify(carRepository).findById(carId);
        verify(imageService).uploadImage(images);
        verify(carRepository).save(car);
    }

    @Test
    void testDeleteCarImagesSuccess() {
        Long carId = 1L;
        List<String> imagesToDelete = List.of("image1.jpg", "image2.jpg");
        DeleteImageRequest request = new DeleteImageRequest(imagesToDelete);
        Car car = createTestCar();
        car.setImages(new ArrayList<>(List.of("image1.jpg", "image2.jpg", "image3.jpg")));
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(carRepository.save(any(Car.class))).thenReturn(car);
        doNothing().when(imageService).deleteImage(imagesToDelete);
        GenericResponse result = carService.deleteCarImages(carId, request, securityUser);
        assertNotNull(result);
        verify(carRepository).findById(carId);
        verify(carRepository).save(car);
        verify(imageService).deleteImage(imagesToDelete);
    }

    @Test
    void testDeleteCarImagesNotFound() {
        Long carId = 1L;
        DeleteImageRequest request = mock(DeleteImageRequest.class);
        when(carRepository.findById(carId)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> carService.deleteCarImages(carId, request, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testDeleteCarImagesUnauthorized() {
        Long carId = 1L;
        DeleteImageRequest request = mock(DeleteImageRequest.class);
        SecurityUser securityUser2 = new SecurityUser(2L, "test@example.com",null, new ArrayList<>());
        Car car = createTestCar();
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(UnauthorizedException.class, () -> carService.deleteCarImages(carId, request, securityUser2));
        verify(carRepository).findById(carId);
    }

    @Test
    void testDeleteCarImagesNullImages() {
        Long carId = 1L;
        DeleteImageRequest request = new DeleteImageRequest(List.of("image1.jpg"));
        Car car = createTestCar();
        car.setImages(null);
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(NotFoundException.class, () -> carService.deleteCarImages(carId, request, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testDeleteCarImagesEmptyImages() {
        Long carId = 1L;
        DeleteImageRequest request = new DeleteImageRequest(List.of("image1.jpg"));
        Car car = createTestCar();
        car.setImages(new ArrayList<>());
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(NotFoundException.class, () -> carService.deleteCarImages(carId, request, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testDeleteCarImagesNullRequest() {
        Long carId = 1L;
        DeleteImageRequest request = new DeleteImageRequest(null);
        Car car = createTestCar();
        car.setImages(List.of("image1.jpg"));
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(IllegalArgumentException.class, () -> carService.deleteCarImages(carId, request, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testDeleteCarImagesEmptyRequest() {
        Long carId = 1L;
        DeleteImageRequest request = new DeleteImageRequest(new ArrayList<>());
        Car car = createTestCar();
        car.setImages(List.of("image1.jpg"));
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(IllegalArgumentException.class, () -> carService.deleteCarImages(carId, request, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testDeleteCarImagesNotFoundInCar() {
        Long carId = 1L;
        List<String> imagesToDelete = List.of("nonexistent.jpg");
        DeleteImageRequest request = new DeleteImageRequest(imagesToDelete);
        Car car = createTestCar();
        car.setImages(List.of("image1.jpg", "image2.jpg"));
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        assertThrows(NotFoundException.class, () -> carService.deleteCarImages(carId, request, securityUser));
        verify(carRepository).findById(carId);
    }

    @Test
    void testRegisterVehicle_WebClientFailure() throws IOException {
        MultipartFile[] images = { mock(MultipartFile.class) };
        CreateCarRequest request = new CreateCarRequest(
                4, "Toyota", 2023, "Camry", "Red", "ABC123", 10000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC,
                new BigDecimal("50.00"), "V6", images, List.of("Features")
        );
        List<String> imageUrls = List.of("image1.jpg");
        Car savedCar = createTestCar();

        when(imageService.uploadImage(images)).thenReturn(imageUrls);
        when(carRepository.save(any(Car.class))).thenReturn(savedCar);

        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", savedCar.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.error(new WebClientResponseException(500, "Server Error", null, null, null)));

        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/outlets/{outletId}/location", securityUser.outletId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("Location"));

        assertThrows(WebClientCallException.class, () -> carService.registerVehicle(request, securityUser));
        verify(imageService).uploadImage(images);
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void testGetCompanyCarsForAdminServiceSuccess() {
        Long companyId = 1L;
        List<Long> outletIds = List.of(1L, 2L, 3L);
        CompanyOutletIdsResponse outletResponse = new CompanyOutletIdsResponse(outletIds);
        Car car = Car.builder().carId(1L).outletId(1L).brand("Toyota").year(2023).model("Camry").status(CarStatus.AVAILABLE).color("Blue").fuelType(FuelType.PETROL).transmission(Transmission.MANUAL).dailyRate(BigDecimal.valueOf(50.0)).build();
        Page<Car> carPage = new PageImpl<>(List.of(car));
        RatingResponse ratingResponse = new RatingResponse(4.5, 10);

        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/company/outlets/{companyId}", companyId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(CompanyOutletIdsResponse.class)).thenReturn(Mono.just(outletResponse));

        when(carRepository.findCompanyCars(outletIds, pageable)).thenReturn(carPage);
        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", car.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        Page<CarResponse> result = carService.getCompanyCarsForAdmin(securityUser, pageable);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertThat(result.getContent().getFirst().carId(), is(car.getCarId()));
        assertThat(result.getContent().getFirst().averageRating(), is(4.5));
        assertThat(result.getContent().getFirst().reviewCount(), is(10));
        verify(carRepository).findCompanyCars(outletIds, pageable);
    }

    @Test
    void testGetCompanyCarsForAdminServiceEmpty() {
        Long companyId = 1L;
        List<Long> outletIds = List.of(1L, 2L, 3L);
        CompanyOutletIdsResponse outletResponse = new CompanyOutletIdsResponse(outletIds);
        Page<Car> emptyPage = new PageImpl<>(new ArrayList<>());

        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/company/outlets/{companyId}", companyId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(CompanyOutletIdsResponse.class)).thenReturn(Mono.just(outletResponse));

        when(carRepository.findCompanyCars(outletIds, pageable)).thenReturn(emptyPage);

        Page<CarResponse> result = carService.getCompanyCarsForAdmin(securityUser, pageable);
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        verify(carRepository).findCompanyCars(outletIds, pageable);
        verify(userManagementWebClient).get();
    }

    @Test
    void testGetCompanyCarsServiceSuccess() {
        Long companyId = 1L;
        List<Long> outletIds = List.of(1L, 2L, 3L);
        CompanyOutletIdsResponse outletResponse = new CompanyOutletIdsResponse(outletIds);
        Car car = createTestCar();
        Page<Car> carPage = new PageImpl<>(List.of(car), pageable, 1);
        RatingResponse ratingResponse = new RatingResponse(4.0, 8);

        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/company/outlets/{companyId}", companyId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(CompanyOutletIdsResponse.class)).thenReturn(Mono.just(outletResponse));

        when(carRepository.findCompanyCars(outletIds, Pageable.unpaged())).thenReturn(carPage);
        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", car.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        Page<CarResponse> result = carService.getCompanyCars(companyId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertThat(result.getContent().getFirst().carId(), is(car.getCarId()));
        assertThat(result.getContent().getFirst().averageRating(), is(4.0));
        assertThat(result.getContent().getFirst().reviewCount(), is(8));
        verify(carRepository).findCompanyCars(outletIds, Pageable.unpaged());
        verify(userManagementWebClient).get();
    }

    @Test
    void testGetCompanyCarsServiceEmpty() {
        Long companyId = 1L;
        List<Long> outletIds = List.of(1L, 2L, 3L);
        CompanyOutletIdsResponse outletResponse = new CompanyOutletIdsResponse(outletIds);
        Page<Car> emptyPage = new PageImpl<>(new ArrayList<>());

        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/company/outlets/{companyId}", companyId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(CompanyOutletIdsResponse.class)).thenReturn(Mono.just(outletResponse));

        when(carRepository.findCompanyCars(outletIds, Pageable.unpaged())).thenReturn(emptyPage);

        Page<CarResponse> result = carService.getCompanyCars(companyId, pageable);
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        verify(carRepository).findCompanyCars(outletIds, Pageable.unpaged());
        verify(userManagementWebClient).get();
    }

    @Test
    void testFindCompaniesByCriteriaSuccess() {
        SearchCriteria searchCriteria = SearchCriteria.builder()
                .brand(List.of("Toyota"))
                .fuelType(List.of("PETROL"))
                .build();
        Pageable pageRequest = PageRequest.of(0, 10, Sort.by("name"));
        Car car = createTestCar();
        Page<Car> carPage = new PageImpl<>(List.of(car), pageRequest, 1);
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
        RestResponsePage<CompanyPublicDetailsDTO> restResponsePage = new RestResponsePage<>(List.of(companyDetails), pageRequest, 1);

        try (MockedStatic<Specifications> mockedSpecs = mockStatic(Specifications.class)) {
            Specification<Car> mockSpec = mock(Specification.class);
            mockedSpecs.when(() -> Specifications.hasBrand(any())).thenReturn(mockSpec);
            mockedSpecs.when(() -> Specifications.hasFuelType(any())).thenReturn(mockSpec);
            when(carRepository.findAll(any(Specification.class), eq(pageRequest))).thenReturn(carPage);
        }

        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", car.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(new RatingResponse(4.5, 10)));

        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(restResponsePage));

        Page<CompanyPublicDetailsDTO> result = carService.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertThat(result.getContent().getFirst().companyId(), is(1L));
        assertThat(result.getContent().getFirst().name(), is("Test Company"));
        verify(carRepository, atLeast(1)).findAll(any(Specification.class), eq(pageRequest));
        verify(userManagementWebClient, atLeast(1)).get();
    }

    @Test
    void testFindCompaniesByCriteriaEmptyCarResults() {
        SearchCriteria searchCriteria = SearchCriteria.builder()
                .brand(List.of("Ferrari"))
                .fuelType(List.of("ELECTRIC"))
                .build();
        Pageable pageRequest = PageRequest.of(0, 10, Sort.by("name"));

        try (MockedStatic<Specifications> mockedSpecs = mockStatic(Specifications.class)) {
            Specification<Car> mockSpec = mock(Specification.class);
            mockedSpecs.when(() -> Specifications.hasBrand(any())).thenReturn(mockSpec);
            mockedSpecs.when(() -> Specifications.hasFuelType(any())).thenReturn(mockSpec);
            when(carRepository.findAll(any(Specification.class), eq(pageRequest))).thenReturn(new PageImpl<>(emptyList(), pageRequest, 0));
        }

        Page<CompanyPublicDetailsDTO> result = carService.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());
        verify(carRepository, atLeast(1)).findAll(any(Specification.class), eq(pageRequest));
        verify(userManagementWebClient, never()).get();
    }

    @Test
    void testFindCompaniesByCriteriaWebClientFailure() {
        SearchCriteria searchCriteria = SearchCriteria.builder()
                .brand(List.of("Toyota"))
                .fuelType(List.of("PETROL"))
                .build();
        Pageable pageRequest = PageRequest.of(0, 10, Sort.by("name"));
        Car car = createTestCar();
        Page<Car> carPage = new PageImpl<>(List.of(car), pageRequest, 1);

        try (MockedStatic<Specifications> mockedSpecs = mockStatic(Specifications.class)) {
            Specification<Car> mockSpec = mock(Specification.class);
            mockedSpecs.when(() -> Specifications.hasBrand(any())).thenReturn(mockSpec);
            mockedSpecs.when(() -> Specifications.hasFuelType(any())).thenReturn(mockSpec);
            when(carRepository.findAll(any(Specification.class), eq(pageRequest))).thenReturn(carPage);
        }

        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", car.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(new RatingResponse(4.5, 10)));

        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(Function.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                .thenReturn(Mono.error(new WebClientResponseException(500, "Server Error", null, null, null)));

        assertThrows(WebClientCallException.class, () -> carService.findCompaniesByCriteria(searchCriteria, pageRequest, securityUser));
        verify(carRepository, atLeast(1)).findAll(any(Specification.class), eq(pageRequest));
        verify(userManagementWebClient, atLeast(1)).get();
    }


    @Test
    void testDeleteVehicleSuccess() {
        Long carId = 1L;
        Car car = createTestCar();

        when(carRepository.findCarByCarId(carId)).thenReturn(Optional.of(car));

        GenericResponse response = carService.deleteVehicle(carId, securityUser);

        assertNotNull(response);
        assertEquals("Car deleted from fleet successfully", response.message());
        verify(carRepository).findCarByCarId(carId);
        verify(carRepository).delete(car);
    }

    @Test
    void testDeleteVehicleNotFound() {
        Long carId = 1L;

        when(carRepository.findCarByCarId(carId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> carService.deleteVehicle(carId, securityUser));
        verify(carRepository).findCarByCarId(carId);
    }

    @Test
    void testDeleteVehicleUnauthorized() {
        Long carId = 1L;
        Car car = createTestCar();
        SecurityUser securityUser2 = new SecurityUser(2L, "test@example.com", null, new ArrayList<>());

        when(carRepository.findCarByCarId(carId)).thenReturn(Optional.of(car));

        assertThrows(UnauthorizedException.class, () -> carService.deleteVehicle(carId, securityUser2));
        verify(carRepository).findCarByCarId(carId);
        verify(carRepository, never()).delete(any(Car.class));
    }


    @Test
    void testRegisterVehicleAdminSuccess() throws IOException {
        MultipartFile[] images = { mock(MultipartFile.class) };
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Toyota", 1L, 2023, "Camry", "Blue", "ABC123", 10000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC,
                BigDecimal.valueOf(50.0), "2.5L V4", images, List.of("GPS", "Bluetooth")
        );
        List<String> imageUrls = List.of("image1.jpg");
        Car savedCar = Car.builder()
                .carId(1L)
                .outletId(1L)
                .brand("Toyota")
                .seats(5)
                .year(2023)
                .model("Camry")
                .color("Blue")
                .licensePlate("ABC123")
                .mileage(10000.0)
                .fuelType(FuelType.PETROL)
                .category(CarCategory.SEDAN)
                .dailyRate(BigDecimal.valueOf(50.0))
                .locationName("Downtown")
                .status(CarStatus.AVAILABLE)
                .transmission(Transmission.AUTOMATIC)
                .features(List.of("GPS", "Bluetooth"))
                .engine("2.5L V4")
                .images(imageUrls)
                .build();
        RatingResponse ratingResponse = new RatingResponse(4.5, 10);

        when(imageService.uploadImage(images)).thenReturn(imageUrls);
        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/outlets/{outletId}/location", 1L)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("Downtown"));
        when(carRepository.save(any(Car.class))).thenReturn(savedCar);
        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", savedCar.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        CarResponse result = carService.registerVehicleAdmin(request, securityUser);

        assertNotNull(result);
        assertThat(result.carId(), is(savedCar.getCarId()));
        assertThat(result.brand(), is("Toyota"));
        assertThat(result.model(), is("Camry"));
        assertThat(result.images(), is(imageUrls));
        assertThat(result.averageRating(), is(4.5));
        assertThat(result.reviewCount(), is(10));
        verify(imageService).uploadImage(images);
        verify(userManagementWebClient).get();
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void testRegisterVehicleAdminIOException() throws IOException {
        MultipartFile[] images = { mock(MultipartFile.class) };
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Toyota", 1L, 2023, "Camry", "Blue", "ABC123", 10000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC,
                BigDecimal.valueOf(50.0), "2.5L V4", images, List.of("GPS")
        );
        when(imageService.uploadImage(images)).thenThrow(new IOException("Upload failed"));

        assertThrows(InternalServerErrorException.class, () -> carService.registerVehicleAdmin(request, securityUser));
        verify(imageService).uploadImage(images);
        verify(userManagementWebClient, never()).get();
        verify(carRepository, never()).save(any(Car.class));
    }

    @Test
    void testRegisterVehicleAdminDataAccessException() throws IOException {
        MultipartFile[] images = { mock(MultipartFile.class) };
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Toyota", 1L, 2023, "Camry", "Blue", "ABC123", 10000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC,
                BigDecimal.valueOf(50.0), "2.5L V4", images, List.of("GPS")
        );
        List<String> imageUrls = List.of("image1.jpg");

        when(imageService.uploadImage(images)).thenReturn(imageUrls);
        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/outlets/{outletId}/location", 1L)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("Downtown"));
        when(carRepository.save(any(Car.class))).thenThrow(new DataAccessException("Database error") {});

        assertThrows(InternalServerErrorException.class, () -> carService.registerVehicleAdmin(request, securityUser));
        verify(imageService).uploadImage(images);
        verify(userManagementWebClient).get();
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void testRegisterVehicleAdminNullImages() throws IOException {
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Honda", 1L, 2022, "Civic", "Red", "XYZ789", 15000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.MANUAL,
                BigDecimal.valueOf(45.0), "2.0L V4", null, List.of("Air Conditioning")
        );
        Car savedCar = Car.builder()
                .carId(2L)
                .outletId(1L)
                .brand("Honda")
                .seats(5)
                .year(2022)
                .model("Civic")
                .color("Red")
                .licensePlate("XYZ789")
                .mileage(15000.0)
                .fuelType(FuelType.PETROL)
                .category(CarCategory.SEDAN)
                .dailyRate(BigDecimal.valueOf(45.0))
                .locationName("Downtown")
                .status(CarStatus.AVAILABLE)
                .transmission(Transmission.MANUAL)
                .features(List.of("Air Conditioning"))
                .engine("2.0L V4")
                .images(new ArrayList<>())
                .build();
        RatingResponse ratingResponse = new RatingResponse(0.0, 0);

        when(imageService.uploadImage(null)).thenReturn(new ArrayList<>());
        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/outlets/{outletId}/location", 1L)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("Downtown"));
        when(carRepository.save(any(Car.class))).thenReturn(savedCar);
        when(reviewServicewebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/reviews/cars/{carId}/ratings", savedCar.getCarId())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(RatingResponse.class)).thenReturn(Mono.just(ratingResponse));

        CarResponse result = carService.registerVehicleAdmin(request, securityUser);

        assertNotNull(result);
        assertThat(result.carId(), is(savedCar.getCarId()));
        assertThat(result.brand(), is("Honda"));
        assertThat(result.model(), is("Civic"));
        assertThat(result.images(), is(emptyList()));
        assertThat(result.averageRating(), is(0.0));
        assertThat(result.reviewCount(), is(0));
        verify(imageService).uploadImage(null);
        verify(userManagementWebClient).get();
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void testRegisterVehicleAdminWebClientFailure() throws IOException {
        // Arrange
        MultipartFile[] images = { mock(MultipartFile.class) };
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Nissan", 1L, 2023, "Altima", "Black", "DEF456", 12000.0,
                FuelType.DIESEL, CarCategory.SUV, Transmission.AUTOMATIC,
                BigDecimal.valueOf(60.0), "3.0L V6", images, List.of("Sunroof")
        );
        List<String> imageUrls = List.of("image1.jpg");

        when(imageService.uploadImage(images)).thenReturn(imageUrls);
        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/outlets/{outletId}/location", 1L)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.error(new WebClientResponseException(500, "Server Error", null, null, null)));

        assertThrows(WebClientCallException.class, () -> carService.registerVehicleAdmin(request, securityUser));
        verify(imageService).uploadImage(images);
        verify(userManagementWebClient).get();
        verify(carRepository, never()).save(any(Car.class));
    }

    @Test
    void testRegisterVehicleAdminNullOutletId() throws IOException {
        SecurityUser nullOutletUser = new SecurityUser(1L, "test@example.com", null, new ArrayList<>());
        MultipartFile[] images = { mock(MultipartFile.class) };
        AdminCreateCarRequest request = new AdminCreateCarRequest(
                5, "Toyota", 1L, 2023, "Camry", "Blue", "ABC123", 10000.0,
                FuelType.PETROL, CarCategory.SEDAN, Transmission.AUTOMATIC,
                BigDecimal.valueOf(50.0), "2.5L V4", images, List.of("GPS")
        );
        List<String> imageUrls = List.of("image1.jpg");

        when(imageService.uploadImage(images)).thenReturn(imageUrls);
        when(userManagementWebClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/api/v1/management/outlets/{outletId}/location", 1L)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("Downtown"));
        when(carRepository.save(any(Car.class))).thenThrow(new DataAccessException("Database error") {});

        assertThrows(InternalServerErrorException.class, () -> carService.registerVehicleAdmin(request, nullOutletUser));
        verify(imageService).uploadImage(images);
        verify(userManagementWebClient).get();
        verify(carRepository).save(any(Car.class));
    }

    private Car createTestCar() {
        return Car.builder().carId(1L).outletId(1L).brand("Toyota").year(2023).model("Camry").color("Red").licensePlate("ABC123").mileage(10000.0).fuelType(FuelType.PETROL).category(CarCategory.SEDAN).dailyRate(new BigDecimal("50.00")).locationName("Location").status(CarStatus.AVAILABLE).transmission(Transmission.AUTOMATIC).features(List.of("Features")).engine("V6").images(new ArrayList<>(List.of("image1.jpg"))).build();
    }
}
