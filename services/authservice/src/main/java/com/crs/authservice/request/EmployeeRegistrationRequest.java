package com.crs.authservice.request;

import com.crs.authservice.constants.StringConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request object for creating a new employee account by an administrator.")
public record EmployeeRegistrationRequest(
        @Schema(description = "Full name of the new employee.", example = "Bob Builder")
        @NotEmpty(message = StringConstants.NOT_EMPTY)
        String fullName,

        @Schema(description = "Email address for the new employee.", example = "bob.b@internal.com")
        @Email(message = StringConstants.EMAIL)
        @NotEmpty
        String email,

        @Schema(description = "Role to assign to the employee (e.g., 'SUPPORT_AGENT', 'ADMIN').", example = "SUPPORT_AGENT")
        @NotEmpty(message = StringConstants.NOT_EMPTY)
        @NotNull(message = StringConstants.NOT_EMPTY)
        String role,

        @Schema(description = "Identifier for the outlet or branch the employee is associated with (optional).", example = "OUTLET-NYC-01")
        Long outletId,

        @Schema(description = " contact number  of the  the employee example ", example = "5546-3211-22")
        String phoneNumber
) {}