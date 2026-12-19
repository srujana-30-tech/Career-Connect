package com.careerconnect.controller;

import com.careerconnect.config.AuthContext;
import com.careerconnect.model.Job;
import com.careerconnect.service.ApplicationService;
import com.careerconnect.service.JobService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * REST controller for browsing, searching, and filtering career opportunities.
 */
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final ApplicationService applicationService;

    public JobController(JobService jobService, ApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    /**
     * GET /api/jobs
     * Returns all available opportunities with alreadyApplied flag for the current student.
     */
    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs(HttpServletRequest request) {
        String studentId = AuthContext.getCurrentUserId(request);
        Set<String> appliedIds = applicationService.getAppliedJobIds(studentId);
        return ResponseEntity.ok(jobService.getAllJobs(appliedIds));
    }

    /**
     * GET /api/jobs/search?query=&type=
     * Searches jobs by title/company/location/skill keyword and filters by JobType enum.
     */
    @GetMapping("/search")
    public ResponseEntity<List<Job>> searchJobs(
            @RequestParam(value = "query", required = false, defaultValue = "") String query,
            @RequestParam(value = "type", required = false, defaultValue = "ALL") String type,
            HttpServletRequest request) {
        String studentId = AuthContext.getCurrentUserId(request);
        Set<String> appliedIds = applicationService.getAppliedJobIds(studentId);
        return ResponseEntity.ok(jobService.searchJobs(query, type, appliedIds));
    }

    /**
     * GET /api/jobs/recent
     * Returns the latest 4 opportunities for the Dashboard.
     */
    @GetMapping("/recent")
    public ResponseEntity<List<Job>> getRecentJobs(
            @RequestParam(value = "limit", required = false, defaultValue = "4") int limit,
            HttpServletRequest request) {
        int safeLimit = Math.max(1, Math.min(limit, 8));
        String studentId = AuthContext.getCurrentUserId(request);
        Set<String> appliedIds = applicationService.getAppliedJobIds(studentId);
        return ResponseEntity.ok(jobService.getRecentJobs(safeLimit, appliedIds));
    }
}
