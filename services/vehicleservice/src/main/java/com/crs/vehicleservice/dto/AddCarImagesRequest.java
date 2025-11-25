package com.crs.vehicleservice.dto;


import com.crs.vehicleservice.util.ImageFiles;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Objects;

import static com.crs.vehicleservice.util.CustomMessages.NOT_NULL_MSG;
import static com.crs.vehicleservice.util.CustomMessages.PHOTO_MUST_BE_VALID;

/**
 * DTO for adding images to a car.
 * This class is used to encapsulate the request data for adding images to a car.
 * It includes validation annotations to ensure that the images are not null and are valid image files.
 */

public record AddCarImagesRequest(
        @NotNull(message = NOT_NULL_MSG)
        @ImageFiles (message = PHOTO_MUST_BE_VALID)
        MultipartFile[] images) {

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AddCarImagesRequest that = (AddCarImagesRequest) o;
        return Objects.deepEquals(images, that.images);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(images);
    }

    @Override
    public String toString() {
        return "AddCarImagesRequest{images=" + Arrays.toString(images) + '}';
    }
}
