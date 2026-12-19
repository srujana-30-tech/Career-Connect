package com.careerconnect.model;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body for POST /api/applications.
 * Note: studentId is NOT taken from the request body;
 * it always comes from the verified Firebase ID token on the backend.
 */
public class ApplyRequest {

    @NotBlank(message = "jobId is required.")
    private String jobId;

    public ApplyRequest() {
    }

    public ApplyRequest(String jobId) {
        this.jobId = jobId;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }
}
