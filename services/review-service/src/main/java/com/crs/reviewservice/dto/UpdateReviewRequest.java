package com.crs.reviewservice.dto;

import com.crs.reviewservice.util.ImageFiles;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.crs.reviewservice.util.CustomMessages.PHOTO_MUST_BE_VALID;

public record UpdateReviewRequest(
        String feedback,

        Integer rating,

        @ImageFiles(message = PHOTO_MUST_BE_VALID)
        List<MultipartFile> images
) {}