package com.careerconnect.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a job or internship opportunity stored in the Firestore "jobs" collection.
 *
 * Notice that Firestore uses a no-arg constructor and public getters/setters
 * to serialize/deserialize documents automatically.
 */
public class Job {

    private String id;
    private String title;
    private String company;
    private String location;

    // ADVANCED JAVA CONCEPT: Enum
    // Strongly typed job category instead of an unchecked String.
    private JobType jobType;

    private List<String> skills = new ArrayList<>();
    private String stipend;

    // ADVANCED JAVA CONCEPT: Autoboxing and Unboxing
    // Using the Integer wrapper class (instead of primitive int) lets this field
    // work seamlessly with Java Collections, Generics, and nullable Firestore data.
    private Integer vacancies;

    // ADVANCED JAVA CONCEPT: Autoboxing and Unboxing
    // Tracks total applications submitted for this job using the Integer wrapper class.
    private Integer applicationCount;

    private String description;
    private String descriptionPreview;
    private String postedAt;

    // Computed per-request for the currently authenticated student (not stored in Firestore)
    private boolean alreadyApplied;

    public Job() {
        // Default constructor required for JSON and Firestore mapping.
        // Autoboxing: primitive 0 is automatically boxed into Integer.valueOf(0).
        this.vacancies = 0;
        this.applicationCount = 0;
    }

    public Job(String id, String title, String company, String location,
               JobType jobType, List<String> skills, String stipend,
               int vacancies, String description, String postedAt) {
        this.id = id;
        this.title = title;
        this.company = company;
        this.location = location;
        this.jobType = jobType;
        this.skills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
        this.stipend = stipend;

        // ADVANCED JAVA CONCEPT: Autoboxing and Unboxing
        // Primitive int parameter 'vacancies' is autoboxed into Integer wrapper.
        this.vacancies = vacancies;
        this.applicationCount = 0;

        this.description = description;
        this.postedAt = postedAt;
    }

    /**
     * Checks whether the job still has open slots.
     *
     * // ADVANCED JAVA CONCEPT: Autoboxing and Unboxing
     * The Integer wrapper 'this.vacancies' is automatically unboxed to primitive int
     * for the comparison (current > 0).
     */
    public boolean hasOpenVacancies() {
        if (this.vacancies == null) {
            return false;
        }
        int primitiveVacancies = this.vacancies; // Explicit unboxing demo
        return primitiveVacancies > 0;
    }

    /**
     * Decrements vacancies by 1 and increments applicationCount by 1.
     *
     * // ADVANCED JAVA CONCEPT: Autoboxing and Unboxing
     * Wrapper -> primitive (unboxing) during arithmetic, then
     * primitive -> wrapper (autoboxing) when assigning back.
     */
    public void recordApplication() {
        int currentVacancies = (this.vacancies != null) ? this.vacancies : 0; // Unboxing
        int currentCount = (this.applicationCount != null) ? this.applicationCount : 0; // Unboxing

        if (currentVacancies > 0) {
            this.vacancies = currentVacancies - 1; // Autoboxing
        }
        this.applicationCount = currentCount + 1; // Autoboxing
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public JobType getJobType() {
        return jobType;
    }

    public void setJobType(JobType jobType) {
        this.jobType = jobType;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
    }

    public String getStipend() {
        return stipend;
    }

    public void setStipend(String stipend) {
        this.stipend = stipend;
    }

    public Integer getVacancies() {
        return vacancies;
    }

    public void setVacancies(Integer vacancies) {
        this.vacancies = vacancies;
    }

    public Integer getApplicationCount() {
        return applicationCount;
    }

    public void setApplicationCount(Integer applicationCount) {
        this.applicationCount = applicationCount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescriptionPreview() {
        return descriptionPreview;
    }

    public void setDescriptionPreview(String descriptionPreview) {
        this.descriptionPreview = descriptionPreview;
    }

    public String getPostedAt() {
        return postedAt;
    }

    public void setPostedAt(String postedAt) {
        this.postedAt = postedAt;
    }

    public boolean isAlreadyApplied() {
        return alreadyApplied;
    }

    public void setAlreadyApplied(boolean alreadyApplied) {
        this.alreadyApplied = alreadyApplied;
    }
}
