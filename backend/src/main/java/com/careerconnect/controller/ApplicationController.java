package com.careerconnect.controller;

import com.careerconnect.config.AuthContext;
import com.careerconnect.model.Application;
import com.careerconnect.model.ApplyRequest;
import com.careerconnect.service.ApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for submitting and tracking student applications.
 */
@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /**
     * POST /api/applications
     * Body: { "jobId": "job-001" }
     * studentId is extracted securely from the verified token (AuthContext).
     */
    @PostMapping
    public ResponseEntity<Application> apply(
            @Valid @RequestBody ApplyRequest applyRequest,
            HttpServletRequest request) {
        String studentId = AuthContext.getCurrentUserId(request);
        Application created = applicationService.applyToJob(studentId, applyRequest.getJobId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * GET /api/applications/my
     * Returns all applications submitted by the currently signed-in student.
     */
    @GetMapping("/my")
    public ResponseEntity<List<Application>> getMyApplications(HttpServletRequest request) {
        String studentId = AuthContext.getCurrentUserId(request);
        return ResponseEntity.ok(applicationService.getApplicationsForStudent(studentId));
    }
}
