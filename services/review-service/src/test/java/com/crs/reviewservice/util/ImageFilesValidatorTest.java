package com.crs.reviewservice.util;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.web.multipart.MultipartFile;

import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ImageFilesValidatorTest {

    private ImageFilesValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new ImageFilesValidator();
        context = mock(ConstraintValidatorContext.class);
    }

    static Stream<TestCase> fileValidationCases() {
        return Stream.of(
                new TestCase(null, true),
                new TestCase(new MultipartFile[]{}, true),
                new TestCase(new MultipartFile[]{null}, false),
                new TestCase(mockFile(true, null, null), false),
                new TestCase(mockFile(false, null, "image/jpeg"), false),
                new TestCase(mockFile(false, "test.jpg", null), false),
                new TestCase(mockFile(false, "test.jpg", "image/jpeg"), true),
                new TestCase(mockFile(false, "test.jpeg", "image/jpeg"), true),
                new TestCase(mockFile(false, "test.png", "image/png"), true),
                new TestCase(mockFile(false, "test.gif", "image/gif"), true),
                new TestCase(mockFile(false, "test.txt", "text/plain"), false),
                new TestCase(mockFile(false, "test.jpg", "text/plain"), false),
                new TestCase(mockFile(false, "test.jpg", "application/octet-stream"), false),
                new TestCase(mockFile(false, "test.txt", "image/jpeg"), false),
                new TestCase(mockFile(false, "testfile", "image/jpeg"), false),
                new TestCase(mockFile(false, "test.JPG", "image/jpeg"), true),
                new TestCase(mockFile(false, "test.JpEg", "image/jpeg"), true),
                new TestCase(mockFile(false, "test.", "image/jpeg"), false),
                new TestCase(mockFile(false, "my.test.file.jpg", "image/jpeg"), true)
        );
    }

    @ParameterizedTest
    @MethodSource("fileValidationCases")
    void testFileValidation(TestCase testCase) {
        boolean result = validator.isValid(testCase.files, context);
        assertThat(result, is(testCase.expectedValid));
    }

    record TestCase(MultipartFile[] files, boolean expectedValid) {}

    private static MultipartFile[] mockFile(boolean isEmpty, String filename, String contentType) {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(isEmpty);
        when(file.getOriginalFilename()).thenReturn(filename);
        when(file.getContentType()).thenReturn(contentType);
        return new MultipartFile[]{file};
    }
}
