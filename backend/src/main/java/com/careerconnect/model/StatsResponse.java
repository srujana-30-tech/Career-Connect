package com.careerconnect.model;

/**
 * Response object for GET /api/stats.
 */
public class StatsResponse {

    // ADVANCED JAVA CONCEPT: Autoboxing and Unboxing
    // Using Integer wrappers to carry counts in the API response DTO.
    private Integer totalJobs;
    private Integer totalApplications;
    private Integer openVacancies;

    public StatsResponse() {
    }

    public StatsResponse(int totalJobs, int totalApplications, int openVacancies) {
        // Primitive ints are autoboxed into Integer wrappers here.
        this.totalJobs = totalJobs;
        this.totalApplications = totalApplications;
        this.openVacancies = openVacancies;
    }

    public Integer getTotalJobs() {
        return totalJobs;
    }

    public void setTotalJobs(Integer totalJobs) {
        this.totalJobs = totalJobs;
    }

    public Integer getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(Integer totalApplications) {
        this.totalApplications = totalApplications;
    }

    public Integer getOpenVacancies() {
        return openVacancies;
    }

    public void setOpenVacancies(Integer openVacancies) {
        this.openVacancies = openVacancies;
    }
}
