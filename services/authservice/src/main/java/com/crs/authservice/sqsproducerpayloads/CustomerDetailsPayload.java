package com.crs.authservice.sqsproducerpayloads;

public record CustomerDetailsPayload

        (Long userid,
         String fullName,
         String email,
         String licenseNumber,
         String countryOfIssue,
         String licenseFileUrl


        ) {
}


