package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.exception.AwsClientException;
import com.crs.usermanagementservice.exception.FileUploadException;
import com.crs.usermanagementservice.exception.InvalidFileTypeException;
import com.crs.usermanagementservice.exception.S3ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LicenseUploadServiceTest {

    @Mock
    private S3Client s3Client;

    @InjectMocks
    private LicenseUploadService licenseUploadService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(licenseUploadService, "bucketName", "test-bucket");
        ReflectionTestUtils.setField(licenseUploadService, "region", "eu-west-1");
    }

    @Test
    void uploadLicenseFile_WithValidPdfFile_ShouldUploadSuccessfully() {
        Long userId = 1L;
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());

        String result = licenseUploadService.uploadLicenseFile(userId, file);

        assertNotNull(result);
        assertTrue(result.contains("https://test-bucket.s3.eu-west-1.amazonaws.com/licenses/"));
        assertTrue(result.contains(".pdf"));
        verify(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void uploadLicenseFile_WithInvalidFileType_ShouldThrowInvalidFileTypeException() {
        Long userId = 1L;
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        InvalidFileTypeException exception = assertThrows(InvalidFileTypeException.class,
                () -> licenseUploadService.uploadLicenseFile(userId, file));

        assertEquals("Only PDF, DOC, or DOCX files are allowed for license uploads", exception.getMessage());
        verify(s3Client, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void uploadLicenseFile_WithNullFile_ShouldThrowIllegalArgumentException() {
        Long userId = 1L;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> licenseUploadService.uploadLicenseFile(userId, null));

        assertEquals("License file cannot be null or empty", exception.getMessage());
        verify(s3Client, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void uploadLicenseFile_WithEmptyFile_ShouldThrowIllegalArgumentException() {
        Long userId = 1L;
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> licenseUploadService.uploadLicenseFile(userId, file));

        assertEquals("License file cannot be null or empty", exception.getMessage());
        verify(s3Client, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void uploadLicenseFile_WhenIOExceptionOccurs_ShouldThrowFileUploadException() throws IOException {
        Long userId = 1L;
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getContentType()).thenReturn("application/pdf");
        when(file.getOriginalFilename()).thenReturn("test.pdf");
        when(file.getInputStream()).thenThrow(new IOException("Test IO exception"));

        FileUploadException exception = assertThrows(FileUploadException.class,
                () -> licenseUploadService.uploadLicenseFile(userId, file));

        assertTrue(exception.getMessage().contains("Failed to read file for S3 upload"));
        verify(s3Client, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void uploadLicenseFile_WhenS3ExceptionOccurs_ShouldThrowS3ServiceException() {
        Long userId = 1L;
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenThrow(S3Exception.builder().statusCode(500).build());

        S3ServiceException exception = assertThrows(S3ServiceException.class,
                () -> licenseUploadService.uploadLicenseFile(userId, file));

        assertTrue(exception.getMessage().contains("S3 service error during upload"));
        assertEquals(500, exception.getStatusCode());
    }

    @Test
    void uploadLicenseFile_WhenSdkClientExceptionOccurs_ShouldThrowAwsClientException() {
        Long userId = 1L;
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenThrow(SdkClientException.builder().message("AWS SDK error").build());

        AwsClientException exception = assertThrows(AwsClientException.class,
                () -> licenseUploadService.uploadLicenseFile(userId, file));

        assertTrue(exception.getMessage().contains("AWS SDK client error during upload"));
    }
}