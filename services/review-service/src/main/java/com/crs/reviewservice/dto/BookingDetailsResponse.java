package com.crs.reviewservice.dto;

import lombok.Builder;

@Builder
public record BookingDetailsResponse(
        Long companyId,
        Long bookingId,
        Long carId,
        Long outletId,
        String carModel,
        String bookingStatus,
        Long customerId,
        String customerName,
        String profilePictureUrl){
}
