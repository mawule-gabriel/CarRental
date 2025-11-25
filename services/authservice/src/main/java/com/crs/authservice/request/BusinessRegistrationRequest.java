package com.crs.authservice.request;

import com.crs.authservice.customvalidations.Password;
import com.crs.authservice.service.Interface.AccountCreationRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import static com.crs.authservice.constants.StringConstants.*;

@Schema(description = "Request object for registering a new business account.")
public record BusinessRegistrationRequest(
        @Schema(description = "Full name of the business administrator.", example = "John Doe", required = true)
        @NotEmpty(message = NOT_EMPTY)
        String fullName,

        @Schema(description = "Email address for the business account.", example = "contact@mybusiness.com", required = true)
        @Email(message = EMAIL)
        String email,

        @Schema(description = "Primary contact phone number for the business.", example = "+1234567890", required = true)
        @NotEmpty(message = NOT_EMPTY)
        String phoneNumber,

        @Schema(description = "Password for the account. Must meet complexity requirements.", example = "Password@123", required = true)
        @Password
        String password,

        @Schema(description = "Confirmation of the password.", example = "Password@123", required = true)
        String confirmPassword,

        @Schema(description = "Official name of the company.", example = "My Awesome Business Inc.", required = true)
        @NotEmpty(message = NOT_EMPTY)
        String companyName,

        @Schema(description = "Country where the business is registered.", example = "USA", required = true)
        @NotEmpty(message = NOT_EMPTY)
        String country,

        @Schema(description = "Geographical longitude of the business location.", example = "-0.1276", required = true)
        @NotNull(message = NOT_EMPTY)
        Double longitude,

        @Schema(description = "Geographical latitude of the business location.", example = "51.5072", required = true)
        @NotNull
        Double latitude
) implements AccountCreationRequest {}