package com.crs.usermanagementservice.dto;

/**
 * Data Transfer Object for company deletion notification
 */
public record CompanyDeletionNotificationDTO(
        Long adminId,
        Long companyId
) {
}