package com.crs.usermanagementservice.repository;

import com.crs.usermanagementservice.entity.BusinessVerification;
import com.crs.usermanagementservice.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BusinessVerificationRepository extends JpaRepository<BusinessVerification, Long> {

    BusinessVerification findByCompanyCompanyid(Long companyId);

    void deleteByCompanyCompanyid(Long companyId);

    /**
     * Finds business verifications by status with pagination
     *
     * @param status   Status to filter by
     * @param pageable Pagination information
     * @return Page of business verifications with the specified status
     */
    Page<BusinessVerification> findByStatus(Status status, Pageable pageable);

}

