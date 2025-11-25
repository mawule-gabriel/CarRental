package com.crs.vehicleservice.util;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

public class ImageFilesValidator implements ConstraintValidator<ImageFiles, MultipartFile[]> {
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif");
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList("image/jpeg", "image/png", "image/gif");

    @Override
    public boolean isValid(MultipartFile[] files, ConstraintValidatorContext context) {
        if (files == null || files.length == 0) {
            return true;
        }

        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                return false;
            }
            String originalFilename = file.getOriginalFilename();
            String contentType = file.getContentType();

            if (originalFilename == null || contentType == null) {
                return false;
            }

            String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
            if (!ALLOWED_EXTENSIONS.contains(extension) || !ALLOWED_MIME_TYPES.contains(contentType)) {
                return false;
            }
        }
        return true;
    }
}