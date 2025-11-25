package com.crs.vehicleservice.dto;


import java.util.List;

public record DeleteImageRequest(
        List<String> imageUrl
) {
}
