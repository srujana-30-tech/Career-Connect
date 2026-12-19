package com.careerconnect.exception;

/**
 * Thrown when client input fails validation or business checks.
 */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
