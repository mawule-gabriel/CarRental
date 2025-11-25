package com.crs.vehicleservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageService {
    private final S3Client s3Client;

    @Value("${aws.s3.bucket.name}")
    private String bucketName;
    private final S3Presigner s3Presigner;

    public List<String> uploadImage(MultipartFile[] files) throws IOException {
        if (files == null || files.length == 0) {
            return new ArrayList<>();
        }

        List<String> imageUrls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }

            String key = "car-images/" + "image_" + UUID.randomUUID() + "_" + file.getOriginalFilename();
            String s3Url = "https://" + bucketName + ".s3.amazonaws.com/" + key;

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));
            imageUrls.add(s3Url);
        }

        return imageUrls;
    }


    public void deleteImage(List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            throw new IllegalArgumentException("No image keys provided for deletion");
        }
        keys.forEach(key -> s3Client.deleteObject(builder -> builder.bucket(bucketName).key(key)));
    }


    public List<String> generatePresignedUrls(List<String> keys) {
        List<String> presignedUrls = new ArrayList<>();
        if (keys == null || keys.isEmpty()) {
            return presignedUrls;
        }

        for (String key : keys) {
            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(10))
                    .getObjectRequest(b -> b.bucket(bucketName).key(key))
                    .build();

            URL presignedUrl = s3Presigner.presignGetObject(presignRequest).url();
            presignedUrls.add(presignedUrl.toString());
        }
        return presignedUrls;
    }
}
