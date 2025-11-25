package com.crs.usermanagementservice.dto;

/**
 * Response DTO for business document upload results.
 *
 * @param companyId     the ID of the company the document belongs to
 * @param documentUrl   the URL where the uploaded document is stored
 * @param status        the status of the upload (e.g., "SUCCESS", "FAILED")
 * @param attemptNumber the number of upload attempts made
 */
public record BusinessDocumentUploadResponse(
        Long companyId,
        String documentUrl,
        String status,
        Integer attemptNumber
) {
}