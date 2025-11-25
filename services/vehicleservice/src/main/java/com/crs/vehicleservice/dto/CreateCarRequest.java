package com.crs.vehicleservice.dto;

import com.crs.vehicleservice.enums.CarCategory;
import com.crs.vehicleservice.enums.FuelType;
import com.crs.vehicleservice.enums.Transmission;
import com.crs.vehicleservice.util.ImageFiles;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.crs.vehicleservice.util.CustomMessages.*;

/**
 * DTO for creating a new car.
 * This record is used to transfer car creation data in API requests.
 */
@Builder
public record CreateCarRequest(

        @NotNull(message = NOT_BLANK_MSG)
        int seats,

        @NotBlank(message = NOT_BLANK_MSG)
        String brand,

        @NotNull(message = NOT_NULL_MSG)
        int year,

        @NotBlank(message = NOT_BLANK_MSG)
        String model,

        @NotBlank(message = NOT_BLANK_MSG)
        String color,

        @NotBlank(message = NOT_BLANK_MSG)
        String licensePlate,

        @NotNull(message = NOT_NULL_MSG)
        double mileage,

        @NotNull(message = NOT_NULL_MSG)
        FuelType fuelType,

        @NotNull(message = NOT_NULL_MSG)
        CarCategory category,

        @NotNull(message = NOT_NULL_MSG)
        Transmission transmission,

        @NotNull(message = NOT_NULL_MSG)
        BigDecimal dailyRate,

        @NotBlank(message = NOT_BLANK_MSG)
        String engine,

        @ImageFiles(message = PHOTO_MUST_BE_VALID)
        MultipartFile[] images,

        List<String> features) {
        @Override
        public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                CreateCarRequest that = (CreateCarRequest) o;
                return Objects.deepEquals(images, that.images);
        }

        @Override
        public int hashCode() {
                return Arrays.hashCode(images);
        }

        @Override
        public String toString() {
                return "CreateCarRequest{" +
                        "images=" + Arrays.toString(images) +
                        '}';
        }
}

