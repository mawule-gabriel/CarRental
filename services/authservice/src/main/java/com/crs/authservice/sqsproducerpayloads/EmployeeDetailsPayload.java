package com.crs.authservice.sqsproducerpayloads;

public record EmployeeDetailsPayload(

        Long userId,
        String email,
        Long outletId,
        String fullName,
        String phoneNumber,
        String role
) {
}
