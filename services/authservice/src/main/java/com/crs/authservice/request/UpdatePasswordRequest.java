package com.crs.authservice.request;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request for a logged-in user to update their password.")
public record UpdatePasswordRequest(
        @Schema(description = "The new password the user wants to set.", example = "AnotherNewP@ssw0rd", required = true)
        String newPassword,

        @Schema(description = "The user's current (old) password.", example = "MyOldSecureP@ss!", required = true)
        String oldPassword
) {}