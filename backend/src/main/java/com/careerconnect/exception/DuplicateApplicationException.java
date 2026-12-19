package com.careerconnect.exception;

/**
 * Thrown when a student tries to apply to the same job more than once.
 */
public class DuplicateApplicationException extends RuntimeException {
    public DuplicateApplicationException(String message) {
        super(message);
    }
}
