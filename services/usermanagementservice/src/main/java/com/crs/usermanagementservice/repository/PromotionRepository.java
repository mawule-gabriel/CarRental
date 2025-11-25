package com.crs.usermanagementservice.repository;

import com.crs.usermanagementservice.dto.CompanyPromotionDto;
import com.crs.usermanagementservice.entity.Promotion;
import com.crs.usermanagementservice.enums.PromotionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link Promotion} entities.
 * <p>
 * Provides methods to retrieve promotions by company ID, status, and date ranges,
 * as well as pagination support.
 * </p>
 */
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    /**
     * Finds promotions by company ID and sorts them by creation date in descending order.
     *
     * @param companyId the ID of the company
     * @param pageable  pagination information
     * @return a page of promotions for the specified company, sorted by creation date
     */
    Page<Promotion> findByCompanyCompanyidOrderByCreatedAtDesc(Long companyId, Pageable pageable);

    /**
     * Finds active promotions for a specific company based on the provided status and current date.
     *
     * @param companyId   the ID of the company
     * @param status      the status of the promotion
     * @param currentDate the current date to check against promotion end dates
     * @return a list of active promotions for the specified company
     */
    @Query("SELECT p FROM Promotion p WHERE p.company.companyid = :companyId " +
            "AND p.status = :status " +
            "AND p.endDate >= :currentDate " +
            "ORDER BY p.createdAt DESC")
    List<Promotion> findActivePromotionsByCompanyId(
            @Param("companyId") Long companyId,
            @Param("status") PromotionStatus status,
            @Param("currentDate") LocalDateTime currentDate
    );

    /**
     * Finds currently running promotions for a specific company based on the provided status and current date.
     *
     * @param companyId   the ID of the company
     * @param status      the status of the promotion
     * @param currentDate the current date to check against promotion dates
     * @return a list of currently running promotions for the specified company
     */
    @Query("SELECT p FROM Promotion p WHERE p.company.companyid = :companyId " +
            "AND p.status = :status " +
            "AND p.startDate <= :currentDate " +
            "AND p.endDate >= :currentDate " +
            "ORDER BY p.createdAt DESC")
    List<Promotion> findCurrentlyRunningPromotionsByCompanyId(
            @Param("companyId") Long companyId,
            @Param("status") PromotionStatus status,
            @Param("currentDate") LocalDateTime currentDate
    );


    /**
     * Finds expired promotions for a specific company based on the current date.
     *
     * @param companyId   the ID of the company
     * @param currentDate the current date to check against promotion end dates
     * @return a list of expired promotions for the specified company
     */
    @Query("SELECT p FROM Promotion p WHERE p.company.companyid = :companyId " +
            "AND p.status = 'ACTIVE' " +
            "AND p.endDate < :currentDate")
    List<Promotion> findExpiredPromotionsByCompanyId(
            @Param("companyId") Long companyId,
            @Param("currentDate") LocalDateTime currentDate
    );

    /**
     * Finds all promotions for a specific company, ordered by creation date in descending order.
     *
     * @param companyId the ID of the company
     * @return a list of all promotions for the specified company, sorted by creation date
     */
    @Query("SELECT p FROM Promotion p WHERE p.company.companyid = :companyId ORDER BY p.createdAt DESC")
    List<Promotion> findAllPromotionsByCompanyId(@Param("companyId") Long companyId);


    @Query("""
                SELECT new com.crs.usermanagementservice.dto.CompanyPromotionDto(
                    o.latitude,
                    o.longitude,
                    o.locationName,
                    c.companyid,
                    c.taxRate,
                    p.discountType,
                    p.discountValue,
                    p.maximumDiscountAmount,
                    p.minimumBookingAmount
                )
                FROM Outlet o
                 JOIN o.company c
                LEFT JOIN Promotion p ON p.company = c
                  AND p.status = com.crs.usermanagementservice.enums.PromotionStatus.ACTIVE
                  AND p.startDate <= CURRENT_TIMESTAMP
                  AND p.endDate >= CURRENT_TIMESTAMP
                  AND p.minimumBookingAmount <= :customerBookingCost
                   WHERE o.outletid = :outletId
                ORDER BY p.minimumBookingAmount DESC
            
            """)
    Optional<CompanyPromotionDto> findTopPromotionDetailsByOutletAndCost(
            @Param("outletId") Long outletId,
            @Param("customerBookingCost") BigDecimal customerBookingCost
    );




}