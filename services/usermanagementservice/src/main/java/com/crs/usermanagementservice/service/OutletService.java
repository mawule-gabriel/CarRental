package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.dto.CompanyOutletIdsResponse;
import com.crs.usermanagementservice.dto.CompanyOutletsDetails;
import com.crs.usermanagementservice.dto.CreatedOutletResponse;
import com.crs.usermanagementservice.dto.OutletUpdateDTO;
import com.crs.usermanagementservice.entity.Outlet;
import com.crs.usermanagementservice.security.SecurityUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing {@link Outlet} entities.
 * <p>
 * Provides methods to retrieve, save, and delete outlets, including
 * pagination and branch code generation.
 * </p>
 */
public interface OutletService {
    List<Outlet> findByCompanyId(Long companyId);

    Page<Outlet> findByCompanyId(Long companyId, Pageable pageable);

    Optional<Outlet> findById(Long outletId);

    Outlet save(Outlet outlet);

    void deleteById(Long outletId);

    void deleteByCompanyId(Long companyId);

    List<Outlet> findAll();

    String generateBranchCode(String outletName);

    boolean existsByCompanyIdAndOutletId(Long companyId, Long outletId);

    CreatedOutletResponse updateOutlet(Long outletId, OutletUpdateDTO updateDTO);


    boolean deleteOutlet(Long outletId);

    /**
     * Retrieves the outlet IDs for a specific company.
     *
     * @param companyId the unique identifier of the company
     * @return a response object containing the list of outlet IDs for the specified company
     * @author Edem
     */
    CompanyOutletIdsResponse getCompanyOutletIds(Long companyId);

    /**
     * Returns the location of an outlet based on its outlet Id.
     * @param outletId the ID of the outlet
     * @return the location of the outlet
     * @author Edem
     */
    String findOutletLocation(Long outletId);

    /**
     * Retrieves details about outlets for a specific company.
     * @param securityUser the currently authenticated business admin
     * @return a list of CompanyOutletsDetails objects containing details about the outlets for the specified company
     * @author Edem
     */
    List<CompanyOutletsDetails> getCompanyOutletsDetails(SecurityUser securityUser);
}
