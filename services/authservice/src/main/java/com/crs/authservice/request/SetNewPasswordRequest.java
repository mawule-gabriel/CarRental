package com.crs.authservice.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;


public record SetNewPasswordRequest (
        @Size(max = 24,min =8)
        @NotEmpty (message = "password cannot be empty") String newPassword, String token) {


}
