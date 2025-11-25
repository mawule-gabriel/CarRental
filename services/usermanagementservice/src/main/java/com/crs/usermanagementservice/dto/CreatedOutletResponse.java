package com.crs.usermanagementservice.dto;

import com.crs.usermanagementservice.entity.Outlet;

/**
 * A DTO representing the details of an outlet after it has been created.
 * <p>
 * Includes identifying information, location, contact, and status data.
 *
 * @param id           the unique identifier of the outlet
 * @param name         the name of the outlet
 * @param branchCode   the branch code associated with the outlet
 * @param locationName the name of the outlet's location
 * @param latitude     the geographic latitude of the outlet
 * @param longitude    the geographic longitude of the outlet
 * @param contactPhone the contact phone number for the outlet
 * @param managerName  the name of the outlet manager
 * @param status       the current status of the outlet
 */
public record CreatedOutletResponse(
        Long id,
        String name,
        String branchCode,
        String locationName,
        Double latitude,
        Double longitude,
        String contactPhone,
        String outletEmail,
        String managerName,
        String status
) {
    public static CreatedOutletResponse fromOutlet(Outlet outlet) {
        return new CreatedOutletResponse(
                outlet.getOutletid(),
                outlet.getName(),
                outlet.getBranchCode(),
                outlet.getLocationName(),
                outlet.getLatitude(),
                outlet.getLongitude(),
                outlet.getContactPhone(),
                outlet.getOutletEmail(),
                outlet.getManagerName(),
                outlet.getStatus()
        );
    }
}
