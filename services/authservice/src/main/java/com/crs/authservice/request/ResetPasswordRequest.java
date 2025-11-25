package com.crs.authservice.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Request to finalize a password reset process.")
public record ResetPasswordRequest (
        @Schema(description = "The new password for the account.", example = "MyNewSecureP@ss!")
        @NotEmpty (message = "password cannot be empty")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$")
        String newPassword,
        @NotEmpty(message = " confirm password cannot be empty")
        String confirmPassword,
        @Schema(description = "The password reset token received via email.")
        String resetToken
) {}