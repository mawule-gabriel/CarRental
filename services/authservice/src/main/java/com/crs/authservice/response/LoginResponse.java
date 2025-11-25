package com.crs.authservice.response;


public record LoginResponse(
        String fullName,
        String email,
        String role,
        String jwtToken) {


}
