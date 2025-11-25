package com.crs.usermanagementservice.service.impl;

import com.crs.usermanagementservice.dto.CompanyOutletIdsResponse;
import com.crs.usermanagementservice.dto.CompanyOutletsDetails;
import com.crs.usermanagementservice.dto.CreatedOutletResponse;
import com.crs.usermanagementservice.dto.OutletUpdateDTO;
import com.crs.usermanagementservice.entity.Outlet;
import com.crs.usermanagementservice.exception.ResourceNotFoundException;
import com.crs.usermanagementservice.repository.OutletRepository;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.OutletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementation of the {@link OutletService} interface.
 * <p>
 * Handles business logic related to outlet management, including creation,
 * retrieval, deletion, and branch code generation. Relies on {@link OutletRepository}
 * for data access operations.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OutletServiceImpl implements OutletService {

    private final OutletRepository outletRepository;
    private static final AtomicInteger BRANCH_COUNTER = new AtomicInteger(1);

    /**
     * Retrieves all outlets for the given company ID.
     */
    @Override
    public List<Outlet> findByCompanyId(Long companyId) {
        return outletRepository.findByCompanyCompanyid(companyId);
    }

    /**
     * Retrieves a paginated list of outlets for the given company ID.
     */
    @Override
    public Page<Outlet> findByCompanyId(Long companyId, Pageable pageable) {
        return outletRepository.findByCompanyCompanyid(companyId, pageable);
    }

    /**
     * Finds an outlet by its ID.
     */
    @Override
    public Optional<Outlet> findById(Long outletId) {
        return outletRepository.findById(outletId);
    }

    /**
     * Saves an outlet, generating a branch code if missing.
     */
    @Override
    public Outlet save(Outlet outlet) {
        if (outlet.getBranchCode() == null || outlet.getBranchCode().isEmpty()) {
            outlet.setBranchCode(generateBranchCode(outlet.getName()));
        }
        return outletRepository.save(outlet);
    }

    /**
     * Deletes an outlet by its ID.
     */
    @Override
    public void deleteById(Long outletId) {
        outletRepository.deleteById(outletId);
    }

    /**
     * Deletes all outlets for a given company ID.
     */
    @Override
    public void deleteByCompanyId(Long companyId) {
        outletRepository.deleteByCompanyCompanyid(companyId);
    }

    /**
     * Retrieves all outlets.
     */
    @Override
    public List<Outlet> findAll() {
        return outletRepository.findAll();
    }

    /**
     * Generates a branch code based on the outlet name.
     */
    @Override
    public String generateBranchCode(String outletName) {
        if (outletName == null || outletName.length() < 2) {
            throw new IllegalArgumentException("Outlet name must be at least 2 characters long");
        }

        String prefix = outletName.substring(0, 2).toUpperCase();

        int sequenceNumber = BRANCH_COUNTER.getAndIncrement();

        return String.format("%s%03d", prefix, sequenceNumber);
    }

    /**
     * Checks if an outlet exists for the given company and outlet IDs.
     */
    @Override
    public boolean existsByCompanyIdAndOutletId(Long companyId, Long outletId) {
        return outletRepository.existsByCompanyCompanyidAndOutletid(companyId, outletId);
    }

    /**
     * Updates an existing outlet with the provided details.
     *
     * @param outletId  the ID of the outlet to update
     * @param updateDTO the DTO containing updated outlet details
     * @return the updated outlet response
     */
    @Override
    public CreatedOutletResponse updateOutlet(Long outletId, OutletUpdateDTO updateDTO) {
        Outlet outlet = outletRepository.findById(outletId)
                .orElseThrow(() -> new ResourceNotFoundException("Outlet not found"));

        if (updateDTO.name() != null) outlet.setName(updateDTO.name());
        if (updateDTO.locationName() != null) outlet.setLocationName(updateDTO.locationName());
        if (updateDTO.latitude() != null) outlet.setLatitude(updateDTO.latitude());
        if (updateDTO.longitude() != null) outlet.setLongitude(updateDTO.longitude());
        if (updateDTO.contactPhone() != null) outlet.setContactPhone(updateDTO.contactPhone());
        if (updateDTO.outletEmail() != null) outlet.setOutletEmail(updateDTO.outletEmail());
        if (updateDTO.managerName() != null) outlet.setManagerName(updateDTO.managerName());
        if (updateDTO.status() != null) outlet.setStatus(updateDTO.status());

        Outlet savedOutlet = outletRepository.save(outlet);
        return CreatedOutletResponse.fromOutlet(savedOutlet);
    }

    /**
     * Deletes an outlet by its ID.
     *
     * @param outletId the ID of the outlet to delete
     * @return true if the deletion was successful, false otherwise
     */
    @Override
    public boolean deleteOutlet(Long outletId) {
        try {
            outletRepository.deleteById(outletId);
            return true;
        } catch (Exception e) {
            log.error("Failed to delete outlet: {}", e.getMessage());
            return false;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompanyOutletIdsResponse getCompanyOutletIds(Long companyId) {
        List<Long> response = outletRepository.getCompanyOutletIds(companyId);
        return new CompanyOutletIdsResponse(response);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String findOutletLocation(Long outletId) {
        return outletRepository.findLocationNameByOutletId(outletId);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public List<CompanyOutletsDetails> getCompanyOutletsDetails(SecurityUser securityUser) {
        Long companyId = securityUser.companyId();

        return outletRepository.getCompanyOutletsDetails(companyId);
    }

}
