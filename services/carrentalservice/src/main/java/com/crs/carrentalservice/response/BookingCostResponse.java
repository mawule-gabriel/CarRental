package com.crs.carrentalservice.response;
import java.math.BigDecimal;
public record BookingCostResponse(
        int rentalDuration,
        BigDecimal baseCost,
        BigDecimal taxAmount,
        BigDecimal totalEstimatedCost,
        String vehicleName,
        String locationName,
        String vehicleImageUrl,
        BigDecimal securityDeposit,
        String licensePlate,
        BigDecimal discountValue,
        Long companyId,
        Long vehicleId

) {
}


