package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.exception.AwsClientException;
import com.crs.usermanagementservice.exception.FileUploadException;
import com.crs.usermanagementservice.exception.InvalidFileTypeException;
import com.crs.usermanagementservice.exception.S3ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class LicenseUploadService {

    private static final Logger LOG = LoggerFactory.getLogger(LicenseUploadService.class);
    
    /**
     * List of allowed MIME types for license documents.
     * Currently, supports: PDF, DOC, and DOCX formats.
     */
    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    /**
     * The S3 client used for interacting with AWS S3 service.
     */
    private final S3Client s3Client;
    
    /**
     * The name of the S3 bucket where license files will be stored.
     * Injected from application properties with key 'aws.s3.bucket'.
     */
    @Value("${aws.s3.bucket}")
    private String bucketName;

    /**
     * The AWS region where the S3 bucket is located.
     * Defaults to 'eu-west-1' if not specified in the configuration.
     */
    @Value("${aws.region:eu-west-1}")
    private String region;

    /**
     * Constructs a new LicenseUploadService with the specified S3 client.
     *
     * @param s3Client the S3 client to be used for file operations
     * @throws IllegalArgumentException if s3Client is null
     */
    public LicenseUploadService(S3Client s3Client) {
        if (s3Client == null) {
            throw new IllegalArgumentException("S3Client cannot be null");
        }
        this.s3Client = s3Client;
    }

    /**
     * Uploads a license file to Amazon S3 and returns the public URL.
     *
     * @param userid The ID of the user uploading the file, used to construct the file key.
     * @param file   The MultipartFile to be uploaded.
     * @return The public URL of the uploaded file in S3.
     * @throws FileUploadException      if the upload fails due to I/O issues.
     * @throws S3ServiceException       if the upload fails due to S3 service issues.
     * @throws AwsClientException       if the upload fails due to AWS SDK client-side issues.
     * @throws InvalidFileTypeException if the file type is not allowed.
     */
    public String uploadLicenseFile(Long userid, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("License file cannot be null or empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            LOG.error("Invalid file type: {}", contentType);
            throw new InvalidFileTypeException("Only PDF, DOC, or DOCX files are allowed for license uploads");
        }

        String key = "licenses/" + userid + "_" + UUID.randomUUID() + "_" + getFileExtension(file.getOriginalFilename());
        LOG.info("Uploading file with key '{}' to S3 bucket '{}'", key, bucketName);

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            RequestBody requestBody = RequestBody.fromInputStream(file.getInputStream(), file.getSize());

            s3Client.putObject(putObjectRequest, requestBody);

            String s3Url = String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
            LOG.info("File successfully uploaded to: {}", s3Url);
            return s3Url;

        } catch (IOException e) {
            String errorMessage = String.format("Failed to read file for S3 upload. Key: %s. Error: %s", key, e.getMessage());
            throw new FileUploadException(errorMessage, e);
        } catch (S3Exception e) {
            String errorMessage = String.format("S3 service error during upload. Key: %s. Status Code: %d. Error: %s",
                    key, e.statusCode(), e.getMessage());
            throw new S3ServiceException(errorMessage, e, e.statusCode());
        } catch (SdkClientException e) {
            String errorMessage = String.format("AWS SDK client error during upload. Key: %s. Error: %s",
                    key, e.getMessage());
            throw new AwsClientException(errorMessage, e);
        }
    }

    /**
     * Extracts the file extension from a filename.
     *
     * @param filename the name of the file including its extension
     * @return the file extension including the leading dot (e.g., ".pdf"),
     *         or an empty string if no extension is found or filename is null/empty
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }
}
