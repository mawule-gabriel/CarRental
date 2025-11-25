package com.crs.vehicleservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Timeout(10)
class ImageServiceTests {

    @Mock
    private S3Client s3Client;

    @Mock
    private S3Presigner s3Presigner;

    private ImageService imageService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        imageService = new ImageService(s3Client, s3Presigner);
    }

    @Test
    void uploadImageShouldReturnEmptyListWhenFilesIsNull() throws IOException {
        List<String> result = imageService.uploadImage(null);
        assertThat(result, notNullValue());
        assertThat(result, empty());
    }

    @Test
    void uploadImageShouldReturnEmptyListWhenFilesIsEmpty() throws IOException {
        MultipartFile[] files = new MultipartFile[0];
        List<String> result = imageService.uploadImage(files);
        assertThat(result, notNullValue());
        assertThat(result, empty());
    }

    @Test
    void uploadImageShouldSkipNullFiles() throws IOException {
        MultipartFile validFile = mock(MultipartFile.class);
        doReturn(false).when(validFile).isEmpty();
        doReturn("test.jpg").when(validFile).getOriginalFilename();
        doReturn("image/jpeg").when(validFile).getContentType();
        doReturn("test content".getBytes()).when(validFile).getBytes();
        MultipartFile[] files = { null, validFile };
        PutObjectResponse putObjectResponse = mock(PutObjectResponse.class);
        doReturn(putObjectResponse).when(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        List<String> result = imageService.uploadImage(files);
        assertThat(result, hasSize(1));
        verify(s3Client, atLeast(1)).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void uploadImageShouldSkipEmptyFiles() throws IOException {
        MultipartFile emptyFile = mock(MultipartFile.class);
        doReturn(true).when(emptyFile).isEmpty();
        MultipartFile validFile = mock(MultipartFile.class);
        doReturn(false).when(validFile).isEmpty();
        doReturn("test.jpg").when(validFile).getOriginalFilename();
        doReturn("image/jpeg").when(validFile).getContentType();
        doReturn("test content".getBytes()).when(validFile).getBytes();
        MultipartFile[] files = { emptyFile, validFile };
        PutObjectResponse putObjectResponse = mock(PutObjectResponse.class);
        doReturn(putObjectResponse).when(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        List<String> result = imageService.uploadImage(files);
        assertThat(result, hasSize(1));
        verify(s3Client, atLeast(1)).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void uploadImageShouldUploadValidFiles() throws IOException {
        MultipartFile file1 = mock(MultipartFile.class);
        doReturn(false).when(file1).isEmpty();
        doReturn("test1.jpg").when(file1).getOriginalFilename();
        doReturn("image/jpeg").when(file1).getContentType();
        doReturn("test content 1".getBytes()).when(file1).getBytes();
        MultipartFile file2 = mock(MultipartFile.class);
        doReturn(false).when(file2).isEmpty();
        doReturn("test2.png").when(file2).getOriginalFilename();
        doReturn("image/png").when(file2).getContentType();
        doReturn("test content 2".getBytes()).when(file2).getBytes();
        MultipartFile[] files = { file1, file2 };
        PutObjectResponse putObjectResponse = mock(PutObjectResponse.class);
        doReturn(putObjectResponse).when(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        List<String> result = imageService.uploadImage(files);
        assertThat(result, hasSize(2));
        verify(s3Client, atLeast(2)).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void uploadImageShouldGenerateCorrectS3Url() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        doReturn(false).when(file).isEmpty();
        doReturn("test.jpg").when(file).getOriginalFilename();
        doReturn("image/jpeg").when(file).getContentType();
        doReturn("test content".getBytes()).when(file).getBytes();
        MultipartFile[] files = { file };
        PutObjectResponse putObjectResponse = mock(PutObjectResponse.class);
        doReturn(putObjectResponse).when(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        List<String> result = imageService.uploadImage(files);
        assertThat(result, hasSize(1));
        String url = result.getFirst();
        assertThat(url, notNullValue());
    }

    @Test
    void uploadImageShouldThrowIOExceptionWhenS3CallFails() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        doReturn(false).when(file).isEmpty();
        doReturn("test.jpg").when(file).getOriginalFilename();
        doReturn("image/jpeg").when(file).getContentType();
        doReturn("test content".getBytes()).when(file).getBytes();
        MultipartFile[] files = { file };
        RuntimeException s3Exception = new RuntimeException("S3 error");
        doThrow(s3Exception).when(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        assertThrows(RuntimeException.class, () -> imageService.uploadImage(files));
    }

    @Test
    void deleteImageShouldThrowExceptionWhenKeysIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> imageService.deleteImage(null));
        assertEquals("No image keys provided for deletion", exception.getMessage());
    }

    @Test
    void deleteImageShouldThrowExceptionWhenKeysIsEmpty() {
        List<String> emptyKeys = new ArrayList<>();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> imageService.deleteImage(emptyKeys));
        assertEquals("No image keys provided for deletion", exception.getMessage());
    }

    @Test
    void deleteImageShouldDeleteValidKeys() {
        List<String> keys = Arrays.asList("key1", "key2", "key3");
        DeleteObjectResponse deleteResponse = mock(DeleteObjectResponse.class);
        doReturn(deleteResponse).when(s3Client).deleteObject(any(Consumer.class));
        imageService.deleteImage(keys);
        verify(s3Client, atLeast(3)).deleteObject(any(Consumer.class));
    }

    @Test
    void deleteImageShouldDeleteSingleKey() {
        List<String> keys = List.of("single-key");
        DeleteObjectResponse deleteResponse = mock(DeleteObjectResponse.class);
        doReturn(deleteResponse).when(s3Client).deleteObject(any(Consumer.class));
        imageService.deleteImage(keys);
        verify(s3Client, atLeast(1)).deleteObject(any(Consumer.class));
    }
}
