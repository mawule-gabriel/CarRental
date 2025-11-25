package com.crs.usermanagementservice.controller;

import com.crs.usermanagementservice.security.SecurityUser;
import com.crs.usermanagementservice.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/management/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Operations", description = "Endpoints for system administrators")
public class AdminController {

    private final CompanyService companyService;

    @Operation(
            summary = "Delete a company",
            description = "System administrators can delete a company and all its associated data"
    )
    @ApiResponse(responseCode = "200", description = "Company successfully deleted")
    @ApiResponse(responseCode = "404", description = "Company not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @DeleteMapping("/company/{companyId}")
    public ResponseEntity<String> deleteCompany(
            @PathVariable Long companyId,
            @AuthenticationPrincipal SecurityUser securityUser) {
        boolean success = companyService.deleteCompany(companyId, securityUser.email());
        return success
                ? ResponseEntity.ok("Company successfully deleted")
                : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete company");
    }
}