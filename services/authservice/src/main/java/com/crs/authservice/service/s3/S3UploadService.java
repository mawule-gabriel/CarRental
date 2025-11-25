package com.crs.authservice.service.s3;

import com.crs.authservice.exceptions.InvalidFileTypeException;
import io.awspring.cloud.s3.S3Template;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;


@RequiredArgsConstructor
@Service
public class S3UploadService {

    @Value("${app.s3.bucket}")
    private String bucketName;

    private static final List<String> ALLOWED_CONTENT_TYPES =
            Arrays.asList(
                    "image/jpeg",
                    "image/png",
                    "application/pdf"
            );
    private final S3Template s3Template;
    private final S3Client s3Client;

    public String uploadFileAndGetUrl(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File to upload cannot be null or empty.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new InvalidFileTypeException(" file type not supported");
        }


        String fileExtension = getFileExtension(file.getOriginalFilename());
        String objectKey = "documents/" + UUID.randomUUID() + fileExtension;
        s3Template.upload(bucketName, objectKey, file.getInputStream());

        return s3Client.utilities()
                .getUrl(builder -> builder.bucket(bucketName).key(objectKey))
                .toString();
    }

    private String getFileExtension(String fileName) {
        if (fileName != null && fileName.lastIndexOf(".") != -1) {
            return fileName.substring(fileName.lastIndexOf("."));
        }
        return "";
    }
}
