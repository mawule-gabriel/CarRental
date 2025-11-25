package com.crs.usermanagementservice.repository;

import com.crs.usermanagementservice.entity.Company;
import com.crs.usermanagementservice.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Company findByAdminid(Long adminId);

    @Query("SELECT c FROM Company c JOIN BusinessVerification bv ON c.companyid = bv.company.companyid WHERE bv.status = :status")
    Page<Company> findByVerificationStatus(@Param("status") Status status, Pageable pageable);

    @Query("SELECT c FROM Company c JOIN Outlet o ON c.companyid = o.company.companyid WHERE o.outletid IN :outletIds")
    Page<Company> findCompaniesByOutletIds(@Param("outletIds") Set<Long> outletIds, Pageable pageable);
}