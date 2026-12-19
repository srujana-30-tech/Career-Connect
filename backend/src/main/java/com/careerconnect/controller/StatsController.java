package com.careerconnect.controller;

import com.careerconnect.config.AuthContext;
import com.careerconnect.model.StatsResponse;
import com.careerconnect.service.ApplicationService;
import com.careerconnect.service.JobService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller providing dashboard statistics for the current student.
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final JobService jobService;
    private final ApplicationService applicationService;

    public StatsController(JobService jobService, ApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    /**
     * GET /api/stats
     * Returns total opportunities, total applications by the user, and total open vacancies.
     */
    @GetMapping
    public ResponseEntity<StatsResponse> getStats(HttpServletRequest request) {
        String studentId = AuthContext.getCurrentUserId(request);
        int totalJobs = jobService.getTotalJobCount();
        int totalApplications = applicationService.getApplicationsForStudent(studentId).size();
        int openVacancies = jobService.getTotalOpenVacancies();

        return ResponseEntity.ok(new StatsResponse(totalJobs, totalApplications, openVacancies));
    }
}
