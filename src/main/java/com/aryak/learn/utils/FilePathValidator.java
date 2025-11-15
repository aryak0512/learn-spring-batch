package com.aryak.learn.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Utility class to validate file paths and prevent path traversal attacks
 */
@Slf4j
public class FilePathValidator {

    private static final String UPLOAD_DIR = "uploads";
    private static final String DATA_DIR = "data";
    private static final String RESOURCES_DIR = "src/main/resources";

    /**
     * Validates a file path to prevent path traversal attacks
     *
     * @param userPath The path provided by user/external source
     * @return Validated and normalized path
     * @throws SecurityException if path is invalid or attempts traversal
     */
    public static Path validatePath(String userPath) {
        if (userPath == null || userPath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }

        try {
            Path normalized = Paths.get(userPath).normalize();

            // Check for path traversal attempts
            if (normalized.toString().contains("..")) {
                log.error("Path traversal attempt detected: {}", userPath);
                throw new SecurityException("Path traversal attempt detected");
            }

            // Check for absolute paths (restrict to relative paths only)
            if (normalized.isAbsolute()) {
                log.warn("Absolute path provided: {}", userPath);
                // Allow absolute paths but log for monitoring
            }

            return normalized;
        } catch (Exception e) {
            log.error("Invalid file path: {}", userPath, e);
            throw new SecurityException("Invalid file path: " + userPath, e);
        }
    }

    /**
     * Validates a file path and ensures it's within an allowed directory
     *
     * @param userPath The path provided by user/external source
     * @param baseDir  The base directory to restrict access to
     * @return Validated path within base directory
     * @throws SecurityException if path is outside base directory
     */
    public static Path validatePathInDirectory(String userPath, String baseDir) {
        Path normalized = validatePath(userPath);
        Path basePath = Paths.get(baseDir).toAbsolutePath().normalize();
        Path resolvedPath = basePath.resolve(normalized).normalize();

        if (!resolvedPath.startsWith(basePath)) {
            log.error("Path traversal outside base directory detected. User path: {}, Base: {}",
                userPath, baseDir);
            throw new SecurityException("Path must be within " + baseDir);
        }

        return resolvedPath;
    }

    /**
     * Validates file extension
     *
     * @param fileName       The file name to validate
     * @param allowedExtensions Array of allowed extensions (e.g., ".csv", ".xlsx")
     * @return true if extension is allowed
     */
    public static boolean isAllowedExtension(String fileName, String... allowedExtensions) {
        if (fileName == null || allowedExtensions == null || allowedExtensions.length == 0) {
            return false;
        }

        String lowerFileName = fileName.toLowerCase();
        for (String ext : allowedExtensions) {
            if (lowerFileName.endsWith(ext.toLowerCase())) {
                return true;
            }
        }

        log.warn("File extension not allowed: {}", fileName);
        return false;
    }

    /**
     * Validates file size
     *
     * @param file        The file to validate
     * @param maxSizeInMB Maximum allowed size in MB
     * @return true if file size is within limit
     */
    public static boolean isFileSizeValid(File file, long maxSizeInMB) {
        if (file == null || !file.exists()) {
            return false;
        }

        long maxSizeInBytes = maxSizeInMB * 1024 * 1024;
        long fileSize = file.length();

        if (fileSize > maxSizeInBytes) {
            log.warn("File size exceeds limit. File: {}, Size: {} bytes, Limit: {} MB",
                file.getName(), fileSize, maxSizeInMB);
            return false;
        }

        return true;
    }

    /**
     * Sanitizes a file name to remove dangerous characters
     *
     * @param fileName The original file name
     * @return Sanitized file name
     */
    public static String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty");
        }

        // Remove any path separators and dangerous characters
        String sanitized = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");

        // Prevent hidden files
        if (sanitized.startsWith(".")) {
            sanitized = "_" + sanitized.substring(1);
        }

        return sanitized;
    }
}
