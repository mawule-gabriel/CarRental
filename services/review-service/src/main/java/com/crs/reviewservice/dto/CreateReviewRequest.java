package com.crs.reviewservice.dto;

import com.crs.reviewservice.util.ImageFiles;
import jakarta.validation.constraints.*;

import java.util.List;

import static com.crs.reviewservice.util.CustomMessages.*;

public record CreateReviewRequest(

        @NotNull(message = BOOKING_ID_REQUIRED)
        @Positive(message = BOOKING_ID_POSITIVE)
        Long bookingId,

        @ImageFiles(message = PHOTO_MUST_BE_VALID)
        List<String> photos,

        @NotNull(message = RATING_REQUIRED)
        @Min(value = 1, message = RATING_MIN)
        @Max(value = 5, message = RATING_MAX)
        Integer rating,

        @Size(max = 1000, message = FEEDBACK_TOO_LONG)
        String feedback

) {
}
