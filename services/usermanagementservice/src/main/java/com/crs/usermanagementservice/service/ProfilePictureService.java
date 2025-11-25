package com.crs.usermanagementservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

import static com.crs.usermanagementservice.util.Constants.*;

/**
 * Handles uploading of user profile pictures to Amazon S3.
 * <p>
 * Validates uploaded files to ensure they are images and within size limits,
 * generates a unique S3 key, uploads the image to a configured S3 bucket,
 * and returns the public URL of the uploaded file.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfilePictureService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    @Value("${aws.region}")
    private String region;

    /**
     * Uploads a profile picture for a user to Amazon S3.
     *
     * @param userId the ID of the user
     * @param file   the profile picture file to upload
     * @return the public URL of the uploaded profile picture
     * @throws IOException if an error occurs during file upload
     */
    public String uploadProfilePicture(Long userId, MultipartFile file) throws IOException {
        validateFile(file);

        String key = String.format("profile-pictures/%d_%s_%s",
                userId, UUID.randomUUID(), file.getOriginalFilename());

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .contentLength(file.getSize())
                .build();

        RequestBody requestBody = RequestBody.fromInputStream(file.getInputStream(), file.getSize());
        s3Client.putObject(putObjectRequest, requestBody);

        String s3Url = String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
        log.info("Profile picture uploaded successfully for user {}: {}", userId, s3Url);

        return s3Url;
    }

    /**
     * Validates the uploaded file to ensure it is a valid image and meets size requirements.
     *
     * @param file the profile picture file to validate
     * @throws IllegalArgumentException if the file is invalid
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(PROFILE_PICTURE_EMPTY);
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException(PROFILE_PICTURE_INVALID_TYPE);
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(FILE_SIZE_EXCEED);
        }
    }
}
