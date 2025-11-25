package com.crs.usermanagementservice.repository;

import com.crs.usermanagementservice.entity.CustomerLicense;
import com.crs.usermanagementservice.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerLicenseRepository extends JpaRepository<CustomerLicense, Long> {
    CustomerLicense findByUserid(Long userid);

    Page<CustomerLicense> findByStatus(Status status, Pageable pageable);
}
