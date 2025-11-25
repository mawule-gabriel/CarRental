package com.crs.usermanagementservice.dto;

import java.util.List;
/**
 * DTO for deactivating outlets.
 * Contains a list of outlet IDs to be deactivated and a reason for deactivation.
 */
public record OutletDeactivationDTO(
        List<Long> outletIds,
        String reason
) {}