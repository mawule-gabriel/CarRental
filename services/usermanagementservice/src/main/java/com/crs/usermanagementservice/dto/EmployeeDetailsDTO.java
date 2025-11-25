package com.crs.usermanagementservice.dto;

public record EmployeeDetailsDTO(
        Long userId,
        String email,
        Long outletId,
        String fullName,
        String role,
        String phoneNumber
) {

}
