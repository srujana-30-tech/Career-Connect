package com.careerconnect.exception;

/**
 * Thrown when a requested job or application does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
