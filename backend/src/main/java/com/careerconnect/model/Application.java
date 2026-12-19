package com.careerconnect.model;

/**
 * Model representing a student's job/internship application
 * stored in the Firestore "applications" collection.
 */
public class Application {

    private String id;
    private String studentId;
    private String jobId;
    private String company;
    private String position;
    private String appliedDate;
    private String status; // Applied, Under Review, Shortlisted, Rejected

    public Application() {
        // Default constructor required for Firestore and Jackson
    }

    public Application(String id, String studentId, String jobId,
                       String company, String position, String appliedDate, String status) {
        this.id = id;
        this.studentId = studentId;
        this.jobId = jobId;
        this.company = company;
        this.position = position;
        this.appliedDate = appliedDate;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(String appliedDate) {
        this.appliedDate = appliedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
