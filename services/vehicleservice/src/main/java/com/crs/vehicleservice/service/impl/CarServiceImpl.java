package com.crs.vehicleservice.service.impl;


import com.crs.vehicleservice.dto.*;
import com.crs.vehicleservice.entity.Car;
import com.crs.vehicleservice.entity.Maintenance;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.exception.InternalServerErrorException;
import com.crs.vehicleservice.exception.NotFoundException;
import com.crs.vehicleservice.exception.UnauthorizedException;
import com.crs.vehicleservice.exception.WebClientCallException;
import com.crs.vehicleservice.repository.CarRepository;
import com.crs.vehicleservice.repository.MaintenanceRepository;
import com.crs.vehicleservice.security.SecurityUser;
import com.crs.vehicleservice.service.CarService;
import com.crs.vehicleservice.service.ImageService;
import com.crs.vehicleservice.util.Specifications;
import com.opencsv.CSVWriter;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.InputStreamResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.crs.vehicleservice.enums.MaintenanceStatus.UPCOMING;
import static com.crs.vehicleservice.util.CustomMessages.*;

/**
 * Service class for handling car-related operations
 * @author Edem
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final ImageService imageService;
    private final MaintenanceRepository maintenanceRepository;
    private final WebClient reviewServiceWebClient;
    private final WebClient userManagementWebClient;
    private String imageUrl;

    private static final String CATEGORY = "category";
    private static final String MODEL = "model";
    private static final String BRAND = "brand";
    private static final String FEATURES = "features";
    private static final String ENGINE = "engine";
    private static final String STATUS = "status";
    private static final String TRANSMISSION = "transmission";

    /**
     {@inheritDoc}
     */
    public Page<CarResponse> getAllCars(Pageable pageable) {
        return carRepository.findAllAvailableCars(pageable).map(this::buildCarResponse);
    }

    @Override
    public Page<Car> getAllCarsInFleet(Pageable pageable, SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        if (userOutlet == null) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }
        return carRepository.findCarsByOutletId(userOutlet, pageable);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<CarResponse> getCompanyCarsForAdmin(SecurityUser securityUser, Pageable pageable) {
        Long companyId = securityUser.companyId();
        CompanyOutletIdsResponse response = getCompanyOutletIds(companyId);
        return carRepository.findCompanyCars(response.outletIds(), pageable).map(this::buildCarResponse);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<CarResponse> getCompanyCars(Long companyId, Pageable pageable) {
        CompanyOutletIdsResponse response = getCompanyOutletIds(companyId);
        return carRepository.findCompanyCars(response.outletIds(), Pageable.unpaged()).map(this::buildCarResponse);
    }

    /**
     {@inheritDoc}
     */
    @Override
    public Car getCarById(Long carId,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        var car =  carRepository.findCarByCarId(carId).orElseThrow(() -> new NotFoundException(CAR_NOT_FOUND));

        if( userOutlet != null && !car.getOutletId().equals(userOutlet)) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }
        return car;
    }

    @Override
    public BookingCarResponse getSpecificCarInfoForBooking(Long id, SecurityUser securityUser) {

        var result = carRepository.findCarDetailsById(id);
        if (result.isEmpty()) {
            throw new EntityNotFoundException("car info not found");

        }

        List<String> images = carRepository.findImagesByCarId(id);
        if (images.isEmpty()) {
            imageUrl = null;
        }

        imageUrl = images.getFirst();
        return new BookingCarResponse
                (result.get().carId(),
                        result.get().outletId(),
                        result.get().brand(),
                        result.get().model(),
                        result.get().year(),
                        result.get().licensePLate(),
                        result.get().dailyRate(),
                        imageUrl,
                        result.get().locationName()

                );

    }

    /**
     {@inheritDoc}
     */
    @Override
    public CarResponse registerVehicle(CreateCarRequest request, SecurityUser securityUser) {
        try {

            List<String> imageUrls = imageService.uploadImage(request.images());
            String locationName = getOutletLocationName(securityUser.outletId());

            Car car = Car.builder()
                    .outletId(securityUser.outletId())
                    .seats(request.seats())
                    .brand(request.brand())
                    .year(request.year())
                    .model(request.model())
                    .color(request.color())
                    .licensePlate(request.licensePlate())
                    .mileage(request.mileage())
                    .fuelType(request.fuelType())
                    .category(request.category())
                    .dailyRate(request.dailyRate())
                    .locationName(locationName)
                    .status(CarStatus.AVAILABLE)
                    .transmission(request.transmission())
                    .features(request.features())
                    .engine(request.engine())
                    .images(imageUrls)
                    .build();

            Car savedCar = carRepository.save(car);

            return buildCarResponse(savedCar);

        } catch (DataAccessException | IOException e) {
            throw new InternalServerErrorException(e.getMessage()) {
            };
        }
    }

    /**
     {@inheritDoc}
     */
    @Override
    public Page<CarResponse> findByCriteria(SearchCriteria searchCriteria, Pageable pageable,SecurityUser securityUser) {
        return categorize(searchCriteria, pageable);
    }

    public Page<CompanyPublicDetailsDTO> findCompaniesByCriteria(SearchCriteria searchCriteria, Pageable pageable, SecurityUser securityUser) {
        Page<CarResponse> response = categorize(searchCriteria, pageable);

        Set<Long> outletIds = response.stream()
                .map(CarResponse::outletId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return getCompanyPublicDetailsDTO(outletIds, pageable);
    }

    private Page<CarResponse> categorize(SearchCriteria searchCriteria, Pageable pageable) {
        Specification<Car> specification = buildSpecification(searchCriteria);
        return carRepository.findAll(specification, pageable).map(this::buildCarResponse);
    }

    private Specification<Car> buildSpecification(SearchCriteria searchCriteria) {
        Specification<Car> specification = Specification.allOf();

        if (searchCriteria == null) {
            return specification;
        }

        List<Specification<Car>> specs = new ArrayList<>();

        addIfNotEmpty(specs, searchCriteria.category(), Specifications::hasCategory);
        addIfNotEmpty(specs, searchCriteria.model(), Specifications::hasModel);
        addIfNotEmpty(specs, searchCriteria.engine(), Specifications::hasEngine);
        addIfNotEmpty(specs, searchCriteria.features(), Specifications::hasFeatures);
        addIfNotEmpty(specs, searchCriteria.brand(), Specifications::hasBrand);
        addIfNotEmpty(specs, searchCriteria.locationName(), Specifications::hasLocation);
        addIfNotEmpty(specs, searchCriteria.fuelType(), Specifications::hasFuelType);
        addIfNotEmpty(specs, searchCriteria.transmission(), Specifications::hasTransmission);

        if (searchCriteria.status() != null) {
            specs.add(Specifications.hasStatus(searchCriteria.status()));
        }

        return specs.stream()
                .reduce(Specification.allOf(), Specification::and);
    }

    private <T> void addIfNotEmpty(List<Specification<Car>> specs, List<T> values, Function<List<T>, Specification<Car>> specBuilder) {
        if (values != null && !values.isEmpty()) {
            specs.add(specBuilder.apply(values));
        }
    }

    /**
     {@inheritDoc}
     */
    @Transactional
    public CarResponse updateCar(Long carId, CarUpdateRequest request, SecurityUser securityUser) {

        Car car = carRepository.findById(carId).orElseThrow(() -> new NotFoundException(CAR_NOT_FOUND));
        Long userOutlet = securityUser.outletId();

        if (!car.getOutletId().equals(userOutlet)) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }

        return updateCar(car, request);
    }

    private CarResponse updateCar(Car car, CarUpdateRequest request) {
        updateField(car::setOutletId, car.getOutletId(), request.outletId());
        updateField(car::setBrand, car.getBrand(), request.brand());
        updateField(car::setYear, car.getYear(), request.year());
        updateField(car::setModel, car.getModel(), request.model());
        updateField(car::setColor, car.getColor(), request.color());
        updateField(car::setLicensePlate, car.getLicensePlate(), request.licensePlate());
        updateField(car::setMileage, car.getMileage(), request.mileage());
        updateField(car::setFuelType, car.getFuelType(), request.fuelType());
        updateField(car::setCategory, car.getCategory(), request.category());
        updateField(car::setTransmission, car.getTransmission(), request.transmission());
        updateField(car::setDailyRate, car.getDailyRate(), request.dailyRate());
        updateField(car::setLocationName, car.getLocationName(), request.locationName());
        updateField(car::setEngine, car.getEngine(), request.engine());
        updateField(car::setFeatures, car.getFeatures(), request.features());
        updateField(car::setStatus, car.getStatus(), request.status());

        Car savedCar = carRepository.save(car);

        return buildCarResponse(savedCar);
    }

    public static <T> void updateField(Consumer<T> setter, T currVal, T newVal) {
        if (newVal == null || newVal.equals(currVal)) {
            return;
        }

        setter.accept(newVal);
    }

    private CarResponse buildCarResponse(Car car){
        RatingResponse response = getVehicleAverageRatingAndReviewCount(car.getCarId());
        Double averageRating = (response.averageRating() != null) ? response.averageRating() : 0.0;
        Integer reviewCount = (response.reviewCount() != null) ? response.reviewCount() : 0;

        return CarResponse.builder()
                .carId(car.getCarId())
                .outletId(car.getOutletId())
                .status(car.getStatus().toString())
                .licensePlate(car.getLicensePlate())
                .mileage(car.getMileage())
                .color(car.getColor())
                .year(car.getYear())
                .brand(car.getBrand())
                .model(car.getModel())
                .color(car.getColor())
                .category(car.getCategory())
                .dailyRate(car.getDailyRate())
                .features(car.getFeatures())
                .locationName(car.getLocationName())
                .images(car.getImages())
                .fuelType(car.getFuelType().toString())
                .transmission(car.getTransmission().toString())
                .averageRating(averageRating)
                .reviewCount(reviewCount)
                .seats(car.getSeats())
                .build();
    }

    /**
     {@inheritDoc}
     */
    public Page<CarResponse> getCarByStatus(CarStatus status, Pageable pageable,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        return carRepository.findByStatus(userOutlet, status, pageable).map(this::buildCarResponse);
    }

    /**
     {@inheritDoc}
     */
    @Override
    public ResponseEntity<InputStreamResource> exportCarsToCsv(HttpServletResponse response,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        try {
            List<Car> cars = carRepository.findCarsByOutletId(userOutlet, Pageable.unpaged()).getContent();

            StringWriter writer = new StringWriter();
            CSVWriter csvWriter = new CSVWriter(writer,
                    com.opencsv.ICSVWriter.DEFAULT_SEPARATOR,
                    com.opencsv.ICSVWriter.DEFAULT_QUOTE_CHARACTER,
                    com.opencsv.ICSVWriter.DEFAULT_ESCAPE_CHARACTER,
                    com.opencsv.ICSVWriter.DEFAULT_LINE_END);

            String[] header = {"outlet_id", BRAND, "year", MODEL, "license_plate", "mileage", "fuel_type", CATEGORY,
                    "daily_rate", "color", TRANSMISSION, STATUS, FEATURES, "location_name", ENGINE, "created_at"};
            csvWriter.writeNext(header);

            for (Car car : cars) {
                String[] data = {
                        String.valueOf(car.getOutletId()),
                        car.getBrand(),
                        String.valueOf(car.getYear()),
                        car.getModel(),
                        car.getLicensePlate(),
                        String.valueOf(car.getMileage()),
                        car.getFuelType().toString(),
                        car.getCategory().toString(),
                        String.valueOf(car.getDailyRate()),
                        car.getColor(),
                        car.getTransmission().toString(),
                        car.getStatus().toString(),
                        String.valueOf(car.getFeatures()),
                        car.getLocationName() != null ? car.getLocationName() : "",
                        car.getEngine(),
                        car.getCreatedAt() != null  ? car.getCreatedAt().toString() : ""
                };
                csvWriter.writeNext(data);
            }

            String csvContent = writer.toString();
            ByteArrayInputStream in = new ByteArrayInputStream(csvContent.getBytes());

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=cars_" + System.currentTimeMillis() + ".csv");
            headers.add("Content-Type", "text/csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body(new InputStreamResource(in));
        } catch (Exception e) {
            throw new InternalServerErrorException(e.getMessage());
        }
    }

    @Override
    public Page<MaintenanceResponse> getUpcomingMaintenanceForCar(Long carId, Pageable pageable,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new NotFoundException(CAR_NOT_FOUND));

        if (userOutlet != null && !car.getOutletId().equals(userOutlet)) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }
        return maintenanceRepository.findUpcomingMaintenanceDatesForCar(carId, pageable);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GenericResponse addCarImages(Long carId, AddCarImagesRequest addCarImagesRequest, SecurityUser securityUser) {

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new NotFoundException(CAR_NOT_FOUND));
        if (securityUser.outletId() != null && !securityUser.outletId().equals(car.getOutletId())) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }
        List<String> imageUrls;
        try {
            imageUrls = imageService.uploadImage(addCarImagesRequest.images());
        } catch (IOException e) {
            throw new InternalServerErrorException(PHOTO_UPLOAD_FAILED);
        }
        List<String> currentImages = car.getImages() != null ? new ArrayList<>(car.getImages()) : new ArrayList<>();
        currentImages.addAll(imageUrls);
        car.setImages(currentImages);
        carRepository.save(car);
        return new GenericResponse(PHOTO_UPLOAD_SUCCESS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GenericResponse deleteCarImages(Long id, DeleteImageRequest request,SecurityUser securityUser) {
        Long userOutlet = securityUser.outletId();
        var car = carRepository.findById(id).orElseThrow(() -> new NotFoundException(CAR_NOT_FOUND));

        if (!car.getOutletId().equals(userOutlet)) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }

        List<String> carImages = car.getImages();
        if (carImages == null || carImages.isEmpty()) {
            throw new NotFoundException(NO_IMAGES_FOUND);
        }

        List<String> imagesToDelete = request.imageUrl();
        if (imagesToDelete == null || imagesToDelete.isEmpty()) {
            throw new IllegalArgumentException(NO_IMAGES_PROVIDED);
        }

        if (!new HashSet<>(carImages).containsAll(imagesToDelete)) {
            throw new NotFoundException(IMAGES_NOT_FOUND);
        }

        carImages.removeAll(imagesToDelete);
        carRepository.save(car);

        imageService.deleteImage(imagesToDelete);
        return new GenericResponse(IMAGE_DELETE_SUCCESS);
    }


    @Override
    public AdminDashboardResponse getDashboardData(Pageable pageable, SecurityUser securityUser, String timeRange) {
        Long userOutlet = securityUser.outletId();
        LocalDate endDate = LocalDate.now();

        int totalCars = carRepository.countByOutletId(userOutlet);
        int availableCars = carRepository.countAvailableCarsByOutletId(userOutlet);

        int carsInMaintenance = carRepository.countCarsInMaintenanceByOutletId(userOutlet);
        int rentedCars = carRepository.countRentedCarsByOutletId(userOutlet);

        LocalDate startDate = "6M".equals(timeRange)
                ? endDate.minusMonths(6).withDayOfMonth(1)
                : endDate.minusMonths(12).withDayOfMonth(1);

        List<MaintenanceCountView> maintenanceCounts = maintenanceRepository.countMonthlyMaintenance(
                startDate, endDate, userOutlet);

        Page<Maintenance> upcomingMaintenances = maintenanceRepository
                .findMaintenanceByOutletIdAndStatus(UPCOMING, userOutlet, pageable);

        return new AdminDashboardResponse(
                totalCars,
                availableCars,
                carsInMaintenance,
                rentedCars,
                maintenanceCounts,
                upcomingMaintenances
        );

    }


    @Override
    public GenericResponse deleteVehicle(Long carId, SecurityUser securityUser){
        var car = carRepository.findCarByCarId(carId).orElseThrow(()-> new NotFoundException(CAR_NOT_FOUND));

        if (securityUser.outletId() != null && !securityUser.outletId().equals(car.getOutletId())) {
            throw new UnauthorizedException(RESTRICTED_ACTION);
        }
        carRepository.delete(car);

        return new GenericResponse(CAR_DELETED_SUCCESS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CarResponse registerVehicleAdmin(AdminCreateCarRequest request, SecurityUser securityUser) {
        try {
            List<String> imageUrls = imageService.uploadImage(request.images());
            String locationName = getOutletLocationName(request.outletId());

            Car car = Car.builder()
                    .outletId(request.outletId())
                    .brand(request.brand())
                    .seats(request.seats())
                    .year(request.year())
                    .model(request.model())
                    .color(request.color())
                    .licensePlate(request.licensePlate())
                    .mileage(request.mileage())
                    .fuelType(request.fuelType())
                    .category(request.category())
                    .dailyRate(request.dailyRate())
                    .locationName(locationName)
                    .status(CarStatus.AVAILABLE)
                    .transmission(request.transmission())
                    .features(request.features())
                    .engine(request.engine())
                    .images(imageUrls)
                    .build();

            Car savedCar = carRepository.save(car);

            return buildCarResponse(savedCar);

        } catch (DataAccessException | IOException e) {
            throw new InternalServerErrorException(e.getMessage()) {
            };
        }
    }

    private String getOutletLocationName (Long outletId) {
        try {
            return userManagementWebClient.get()
                    .uri("/api/v1/management/outlets/{outletId}/location", outletId)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            log.error(FAILED_TO_FETCH_OUTLET_LOCATION + "{}", outletId);
            throw new WebClientCallException(FAILED_TO_FETCH_OUTLET_LOCATION);
        }
    }

    private RatingResponse getVehicleAverageRatingAndReviewCount(Long carId) {
        try {
            return reviewServiceWebClient.get()
                    .uri("/api/reviews/cars/{carId}/ratings", carId)
                    .retrieve()
                    .bodyToMono(RatingResponse.class)
                    .defaultIfEmpty(new RatingResponse(0.0, 0))
                    .block();
        } catch (Exception e) {
            log.error(FAILED_TO_FETCH_AVERAGE_RATING + "{}", carId);
            throw new WebClientCallException(WEBCLIENT_ERROR_MESSAGE);
        }
    }

    private CompanyOutletIdsResponse getCompanyOutletIds(Long companyId) {
        try {
            return userManagementWebClient.get()
                    .uri("/api/v1/management/company/outlets/{companyId}", companyId)
                    .retrieve()
                    .bodyToMono(CompanyOutletIdsResponse.class)
                    .block();
        } catch (Exception e) {
            log.error(FAILED_TO_FETCH_OUTLET_ID + "{}", companyId);
            throw new WebClientCallException(WEBCLIENT_ERROR_MESSAGE);
        }
    }

    private Page<CompanyPublicDetailsDTO> getCompanyPublicDetailsDTO(Set<Long> outletIds, Pageable pageable) {
        if (outletIds.isEmpty()) return Page.empty(pageable);

        try {
            return userManagementWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/management/companies/car-search")
                            .queryParam("outletIds", outletIds)
                            .queryParam("size", pageable.getPageSize())
                            .queryParam("page", pageable.getPageNumber())
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<RestResponsePage<CompanyPublicDetailsDTO>>() {})
                    .block();
        } catch (Exception e) {
            log.error(FAILED_TO_FETCH_COMPANIES);
            throw new WebClientCallException(WEBCLIENT_ERROR_MESSAGE);
        }
    }
}