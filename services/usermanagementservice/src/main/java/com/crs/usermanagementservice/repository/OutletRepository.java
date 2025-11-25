package com.crs.usermanagementservice.repository;

import com.crs.usermanagementservice.dto.CompanyOutletsDetails;
import com.crs.usermanagementservice.entity.Outlet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository interface for managing {@link Outlet} entities.
 * <p>
 * Provides methods for querying, paging, deleting, and checking the existence of outlets
 * based on their associated company.
 * </p>
 */
public interface OutletRepository extends JpaRepository<Outlet, Long> {
    List<Outlet> findByCompanyCompanyid(Long companyCompanyid);

    Page<Outlet> findByCompanyCompanyid(Long companyCompanyid, Pageable pageable);

    void deleteByCompanyCompanyid(Long companyId);

    boolean existsByCompanyCompanyidAndOutletid(Long companyId, Long outletId);

    @Query("SELECT o.outletid FROM Outlet o WHERE o.company.companyid = :companyId")
    List<Long> getCompanyOutletIds(Long companyId);

    @Query("SELECT o.locationName FROM Outlet o WHERE o.outletid = :outletId")
    String findLocationNameByOutletId(@Param("outletId") Long outletId);


    @Query("SELECT new com.crs.usermanagementservice.dto.CompanyOutletsDetails(o.outletid, o.name) " +
            "FROM Outlet o WHERE o.company.companyid = :companyId")
    List<CompanyOutletsDetails> getCompanyOutletsDetails(@Param("companyId") Long companyId);}
