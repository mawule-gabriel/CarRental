package com.crs.authservice.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

@Schema(description = "Request object for authenticating a user.")
public record LoginRequest(
        @Schema(description = "User's registered email address.", example = "user@example.com", required = true)
        @Email(message = "invalid email format")
        @NotEmpty(message = "email cannot be empty")
        String email,

        @Schema(description = "User's password.", example = "Password123!", required = true)
        @NotEmpty (message = "password cannot be empty")
        String password
) {}