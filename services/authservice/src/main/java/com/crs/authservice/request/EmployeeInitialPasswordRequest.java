package com.crs.authservice.request;

import com.crs.authservice.constants.StringConstants;
import com.crs.authservice.customvalidations.Password;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

@Schema(description = "Request for an employee to set their initial password after account creation.")
public record EmployeeInitialPasswordRequest (
        @Schema(description = "Employee's email address.", example = "employee@internal.com", required = true)
        @NotEmpty(message = StringConstants.NOT_EMPTY)
        @Email(message = StringConstants.EMAIL)
        String email,

        @Schema(description = "The temporary password sent to the employee via email.", example = "tempPass123", required = true)
        @Password
        String Password,

        @Schema(description = "The new, permanent password chosen by the employee.", example = "NewStrongP@ssw0rd", required = true)
        String newPassword
) {}