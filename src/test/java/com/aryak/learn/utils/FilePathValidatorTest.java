package com.aryak.learn.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.*;

@DisplayName("FilePathValidator Tests")
class FilePathValidatorTest {

    @Test
    @DisplayName("Should validate simple path successfully")
    void shouldValidateSimplePath() {
        // Given
        String path = "data/employees.csv";

        // When
        Path result = FilePathValidator.validatePath(path);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.toString()).doesNotContain("..");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "../etc/passwd",
        "../../secret.txt",
        "data/../../etc/passwd",
        "./../../config"
    })
    @DisplayName("Should reject path traversal attempts")
    void shouldRejectPathTraversalAttempts(String maliciousPath) {
        // When & Then
        assertThatThrownBy(() -> FilePathValidator.validatePath(maliciousPath))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Path traversal attempt detected");
    }

    @Test
    @DisplayName("Should throw exception for null path")
    void shouldThrowExceptionForNullPath() {
        // When & Then
        assertThatThrownBy(() -> FilePathValidator.validatePath(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("File path cannot be null or empty");
    }

    @Test
    @DisplayName("Should throw exception for empty path")
    void shouldThrowExceptionForEmptyPath() {
        // When & Then
        assertThatThrownBy(() -> FilePathValidator.validatePath(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("File path cannot be null or empty");
    }

    @Test
    @DisplayName("Should throw exception for whitespace only path")
    void shouldThrowExceptionForWhitespaceOnlyPath() {
        // When & Then
        assertThatThrownBy(() -> FilePathValidator.validatePath("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("File path cannot be null or empty");
    }

    @Test
    @DisplayName("Should allow absolute paths")
    void shouldAllowAbsolutePaths() {
        // Given
        String absolutePath = "/Users/test/data/file.csv";

        // When
        Path result = FilePathValidator.validatePath(absolutePath);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isAbsolute()).isTrue();
    }

    @Test
    @DisplayName("Should validate path within directory successfully")
    void shouldValidatePathWithinDirectory(@TempDir Path tempDir) {
        // Given
        String relativePath = "subdir/file.txt";

        // When
        Path result = FilePathValidator.validatePathInDirectory(relativePath, tempDir.toString());

        // Then
        assertThat(result).isNotNull();
        assertThat(result.startsWith(tempDir)).isTrue();
    }

    @Test
    @DisplayName("Should reject path outside base directory")
    void shouldRejectPathOutsideBaseDirectory(@TempDir Path tempDir) {
        // Given
        String maliciousPath = "../../etc/passwd";

        // When & Then
        assertThatThrownBy(() ->
                FilePathValidator.validatePathInDirectory(maliciousPath, tempDir.toString()))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Path must be within");
    }

    @ParameterizedTest
    @ValueSource(strings = {".csv", ".xlsx", ".json", ".txt"})
    @DisplayName("Should allow valid file extensions")
    void shouldAllowValidFileExtensions(String extension) {
        // Given
        String fileName = "data" + extension;

        // When
        boolean result = FilePathValidator.isAllowedExtension(fileName, ".csv", ".xlsx", ".json", ".txt");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Should reject invalid file extensions")
    void shouldRejectInvalidFileExtensions() {
        // Given
        String fileName = "malicious.exe";

        // When
        boolean result = FilePathValidator.isAllowedExtension(fileName, ".csv", ".xlsx", ".json");

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Should be case insensitive for extensions")
    void shouldBeCaseInsensitiveForExtensions() {
        // Given
        String fileName = "Data.CSV";

        // When
        boolean result = FilePathValidator.isAllowedExtension(fileName, ".csv");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Should return false for null filename")
    void shouldReturnFalseForNullFilename() {
        // When
        boolean result = FilePathValidator.isAllowedExtension(null, ".csv");

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Should validate file size within limit")
    void shouldValidateFileSizeWithinLimit(@TempDir Path tempDir) throws IOException {
        // Given
        File file = tempDir.resolve("test.txt").toFile();
        Files.writeString(file.toPath(), "Test content");
        long maxSizeInMB = 1;

        // When
        boolean result = FilePathValidator.isFileSizeValid(file, maxSizeInMB);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Should reject file exceeding size limit")
    void shouldRejectFileExceedingSizeLimit(@TempDir Path tempDir) throws IOException {
        // Given
        File file = tempDir.resolve("large.txt").toFile();
        // Create a file larger than 1MB
        byte[] largeContent = new byte[2 * 1024 * 1024]; // 2MB
        Files.write(file.toPath(), largeContent);
        long maxSizeInMB = 1;

        // When
        boolean result = FilePathValidator.isFileSizeValid(file, maxSizeInMB);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Should return false for non-existent file")
    void shouldReturnFalseForNonExistentFile() {
        // Given
        File nonExistentFile = new File("/non/existent/file.txt");

        // When
        boolean result = FilePathValidator.isFileSizeValid(nonExistentFile, 1);

        // Then
        assertThat(result).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "normal-file.csv",
        "file_with_underscores.txt",
        "file.with.dots.json",
        "file123.xlsx"
    })
    @DisplayName("Should allow safe filenames")
    void shouldAllowSafeFilenames(String filename) {
        // When
        String result = FilePathValidator.sanitizeFileName(filename);

        // Then
        assertThat(result).isEqualTo(filename);
    }

    @Test
    @DisplayName("Should sanitize filename with dangerous characters")
    void shouldSanitizeFilenameWithDangerousCharacters() {
        // Given
        String dangerousFilename = "file/../../../etc/passwd";

        // When
        String result = FilePathValidator.sanitizeFileName(dangerousFilename);

        // Then
        assertThat(result).doesNotContain("/");
        // Dots and underscores are allowed, so .. might still be present but / are replaced
        assertThat(result).matches("[a-zA-Z0-9._-]+");
        assertThat(result).contains("file");
        assertThat(result).contains("passwd");
    }

    @Test
    @DisplayName("Should prevent hidden files")
    void shouldPreventHiddenFiles() {
        // Given
        String hiddenFilename = ".secret";

        // When
        String result = FilePathValidator.sanitizeFileName(hiddenFilename);

        // Then
        assertThat(result).doesNotStartWith(".");
        assertThat(result).startsWith("_");
    }

    @Test
    @DisplayName("Should throw exception for null filename in sanitize")
    void shouldThrowExceptionForNullFilenameInSanitize() {
        // When & Then
        assertThatThrownBy(() -> FilePathValidator.sanitizeFileName(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("File name cannot be null or empty");
    }

    @Test
    @DisplayName("Should throw exception for empty filename in sanitize")
    void shouldThrowExceptionForEmptyFilenameInSanitize() {
        // When & Then
        assertThatThrownBy(() -> FilePathValidator.sanitizeFileName(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("File name cannot be null or empty");
    }

    @Test
    @DisplayName("Should sanitize special characters")
    void shouldSanitizeSpecialCharacters() {
        // Given
        String filename = "file@name#with$special%chars.txt";

        // When
        String result = FilePathValidator.sanitizeFileName(filename);

        // Then
        assertThat(result).isEqualTo("file_name_with_special_chars.txt");
        assertThat(result).matches("[a-zA-Z0-9._-]+");
    }

    @Test
    @DisplayName("Should reject path with .. even after normalization")
    void shouldRejectPathWithDoubleDots() {
        // Given
        String path = "data/./files/../employees.csv";

        // When & Then - This should be rejected because normalized path still contains ..
        assertThatThrownBy(() -> FilePathValidator.validatePath(path))
                .isInstanceOf(SecurityException.class);
    }
}
