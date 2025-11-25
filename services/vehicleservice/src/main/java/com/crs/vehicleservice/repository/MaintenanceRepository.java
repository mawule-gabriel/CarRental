package com.crs.vehicleservice.repository;

import com.crs.vehicleservice.dto.MaintenanceCountView;
import com.crs.vehicleservice.dto.MaintenanceResponse;
import com.crs.vehicleservice.entity.Maintenance;
import com.crs.vehicleservice.enums.MaintenanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long>, JpaSpecificationExecutor<Maintenance> {

    @Query("SELECT m FROM Maintenance m WHERE m.scheduledDate = :date AND m.status = 'UPCOMING'")
    List<Maintenance> findAllUpcomingByScheduledDate(LocalDate date);

    Page<Maintenance> findMaintenancesByOutletId (Long outletId, Pageable pageable);

    @Query("SELECT m FROM Maintenance m JOIN Car c ON m.car.carId = c.carId " +
            "WHERE m.car.carId = :carId AND m.scheduledDate >= CURRENT_DATE ORDER BY m.scheduledDate ASC")
    Page<MaintenanceResponse> findUpcomingMaintenanceDatesForCar(@Param("carId") Long carId, Pageable pageable);

    @Query("SELECT m FROM Maintenance m WHERE m.outletId = :outletId AND " +
            "LOWER(m.vehicle) LIKE LOWER(CONCAT('%', :searchParam, '%')) " +
            "OR LOWER(m.assignedTo) LIKE LOWER(CONCAT('%', :searchParam, '%')) " +
            "OR LOWER(m.maintenanceType) LIKE LOWER(CONCAT('%', :searchParam, '%'))")
    Page<Maintenance> searchMaintenance(@Param("searchParam") String searchParam, @Param("outletId") Long outletId,  Pageable pageable);


    @Query("SELECT m FROM Maintenance m JOIN Car c ON m.car.carId = c.carId WHERE m.outletId = :outletId AND m.status = :status" )
    Page<Maintenance> findMaintenanceByOutletIdAndStatus(MaintenanceStatus status,Long outletId, Pageable pageable);


    /**
     * retrieves maintenance counts over a 12 and 6-month period
     * for chart display
     */
    @Query("""
    SELECT FUNCTION('to_char', m.scheduledDate, 'Mon YYYY') AS period, COUNT(m) AS count
    FROM Maintenance m
    WHERE m.scheduledDate BETWEEN :startDate AND :endDate
      AND m.outletId = :outletId
    GROUP BY FUNCTION('to_char', m.scheduledDate, 'Mon YYYY')
    ORDER BY MIN(m.scheduledDate)
""")
    List<MaintenanceCountView> countMonthlyMaintenance(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("outletId") Long outletId
    );
}
