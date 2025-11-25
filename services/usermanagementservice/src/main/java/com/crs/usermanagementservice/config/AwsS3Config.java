package com.crs.usermanagementservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * AWS S3 client configuration.
 * <p>
 * Sets up a singleton {@link S3Client} bean using the default credentials provider
 * and a region defined in application properties.
 */
@Configuration
public class AwsS3Config {

    private static final Logger LOG = LoggerFactory.getLogger(AwsS3Config.class);

    @Value("${aws.region:eu-west-1}")
    private String region;

    /**
     * Builds and provides an {@link S3Client} bean configured with the specified region
     * and default AWS credentials.
     *
     * @return configured S3 client
     */
    @Bean
    public S3Client s3Client() {
        LOG.info("Creating S3Client with region: {}", region);
        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }
}