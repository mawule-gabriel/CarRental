package com.crs.vehicleservice.repository;

import com.crs.vehicleservice.dto.BookingCarInfo;
import com.crs.vehicleservice.entity.Car;
import com.crs.vehicleservice.enums.CarStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {

    Optional<Car> findCarByCarId(Long carId);


    Page<Car> findCarsByOutletId(Long outletId, Pageable pageable);

    @Query("SELECT c FROM Car c WHERE c.status = 'AVAILABLE'")
    Page<Car> findAllAvailableCars(Pageable pageable);

    Page<Car> findAll(Specification<Car> specification, Pageable pageable);

    Page<Car> findByStatus(Long userOutlet, CarStatus status, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.outletId = :outletId AND c.isDeleted = false")
    int countByOutletId(@Param("outletId") Long outletId);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.outletId = :outletId AND c.status = 'AVAILABLE' AND c.isDeleted = false")
    int countAvailableCarsByOutletId(@Param("outletId") Long outletId);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.outletId = :outletId AND c.status = 'IN_MAINTENACE' AND c.isDeleted = false")
    int countCarsInMaintenanceByOutletId(Long outletId);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.outletId = :outletId AND c.status = 'RENTED' AND c.isDeleted = false")
    int countRentedCarsByOutletId(@Param("outletId") Long outletId);

    @Query("SELECT c FROM Car c WHERE c.outletId IN :outletIds")
    Page<Car> findCompanyCars(List<Long> outletIds, Pageable pageable);


    @Query("""
                SELECT new com.crs.vehicleservice.dto.BookingCarInfo(
                    c.carId,
                    c.outletId,
                    c.brand,
                    c.model,
                    c.year,
                    c.licensePlate,
                    c.locationName,
                    c.dailyRate
                )
                FROM Car c
                WHERE c.carId = :carId
            """)
    Optional<BookingCarInfo> findCarDetailsById(@Param("carId") Long carId);


    @Query("""
                SELECT i
                FROM Car c
                JOIN c.images i
                WHERE c.carId = :carId
            """)
    List<String> findImagesByCarId(@Param("carId") Long carId);

}
