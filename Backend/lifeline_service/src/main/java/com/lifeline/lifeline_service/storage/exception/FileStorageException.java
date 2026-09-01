package com.lifeline.lifeline_service.storage.exception;

/**
 * Thrown for any storage-layer failure: unsupported content type, S3
 * connectivity/config problems, missing object on download, etc.
 *
 * If you already have (or later add) a @RestControllerAdvice
 * GlobalExceptionHandler, add a handler for this that maps it to a 4xx/5xx
 * JSON response — the same pattern auth_service's GlobalExceptionHandler
 * uses for its own exceptions.
 */
public class FileStorageException extends RuntimeException {

    public FileStorageException(String message) {
        super(message);
    }

    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
