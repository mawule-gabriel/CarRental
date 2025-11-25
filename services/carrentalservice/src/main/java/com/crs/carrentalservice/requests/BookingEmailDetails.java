package com.crs.carrentalservice.requests;

public record BookingEmailDetails(
        String bookingCode,
        String recipient,
        String subject,
        String licensePlate,
        String pickupLocation,
        String pickupDate,
        String returnDate,
        String totalAmount,
        String totalDuration,
        String vehicle,
        String emailTemplate
) {
}
