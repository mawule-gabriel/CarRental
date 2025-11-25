package com.crs.authservice.request;

import com.crs.authservice.customvalidations.Password;
import com.crs.authservice.service.Interface.AccountCreationRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

import static com.crs.authservice.constants.StringConstants.EMAIL;
import static com.crs.authservice.constants.StringConstants.NOT_EMPTY;

@Schema(description = "Request object for registering a new customer account.")
public record CustomerRegistrationRequest(
        @Schema(description = "Customer's full name.", example = "Alice Wonder", required = true)
        @NotEmpty(message = NOT_EMPTY)
        String fullName,

        @Schema(description = "Customer's email address.", example = "alice.w@example.com", required = true)
        @Email(message = EMAIL)
        String email,

        @Schema(description = "Password for the customer's account.", example = "SecureP@ss1", required = true)
        @Password
        String password,

        @Schema(description = "Confirmation of the password.", example = "SecureP@ss1", required = true)
        String confirmPassword,

        @Schema(description = "Customer's primary phone number.", example = "+447123456789", required = true)
        @NotEmpty(message = NOT_EMPTY)
        String phoneNumber,

        @Schema(description = "Driver's license number (optional).", example = "ABCD12345678EF")
        String LicenseNumber,

        @Schema(description = "Country of issue for the driver's license (optional).", example = "United Kingdom")
        String countryOfIssue
) implements AccountCreationRequest {}