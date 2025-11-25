package com.crs.usermanagementservice.controller;

import com.crs.usermanagementservice.dto.BusinessDocumentUploadResponse;
import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.BusinessDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/management/business-documents")
@RequiredArgsConstructor
@Tag(name = "Business Documents", description = "APIs for managing business verification documents")
public class BusinessDocumentController {

    private final BusinessDocumentService businessDocumentService;

    @Operation(summary = "Upload business verification document")
    @PreAuthorize("hasRole('BUSINESSADMIN')")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BusinessDocumentUploadResponse> uploadBusinessDocument(
            @RequestParam Long companyId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal SecurityUser securityUser) {
        BusinessDocumentUploadResponse response = businessDocumentService.uploadBusinessDocument(companyId, file, securityUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}