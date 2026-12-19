package com.careerconnect.exception;

/**
 * Thrown when a student tries to apply to a job with 0 remaining vacancies.
 */
public class NoVacanciesException extends RuntimeException {
    public NoVacanciesException(String message) {
        super(message);
    }
}
