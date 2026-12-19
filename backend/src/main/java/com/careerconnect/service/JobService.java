package com.careerconnect.service;

import com.careerconnect.config.FirebaseConfig;
import com.careerconnect.exception.ResourceNotFoundException;
import com.careerconnect.model.Job;
import com.careerconnect.model.JobType;
import com.careerconnect.util.DataManager;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutionException;

/**
 * Service layer for managing job and internship opportunities.
 *
 * Demonstrates:
 *  - Enum (JobType)
 *  - Autoboxing and Unboxing (Integer vacancies, applicationCount)
 *  - String Handling (trim, toLowerCase, toUpperCase, equalsIgnoreCase, contains, substring)
 *  - Collection Framework (ArrayList<Job>)
 *  - Generics (DataManager<Job> with Predicate<Job> filtering)
 */
@Service
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);
    private static final String JOBS_COLLECTION = "jobs";
    private static final int PREVIEW_MAX_LENGTH = 110;

    private final FirebaseConfig firebaseConfig;

    // ADVANCED JAVA CONCEPT: Generics
    // Type-safe DataManager specialized for Job objects.
    private final DataManager<Job> jobManager =
            new DataManager<>(job -> job != null ? job.getId() : null);

    public JobService(FirebaseConfig firebaseConfig) {
        this.firebaseConfig = firebaseConfig;
    }

    /**
     * Loads all jobs from Firestore into an ArrayList<Job> and refreshes DataManager<Job>.
     * In explicit demo mode, returns jobs directly from DataManager<Job>.
     */
    public ArrayList<Job> loadJobs() {
        // ADVANCED JAVA CONCEPT: Collection Framework (ArrayList)
        ArrayList<Job> loadedJobs = new ArrayList<>();

        if (firebaseConfig.isFirebaseReady()) {
            try {
                Firestore db = firebaseConfig.getFirestore();
                ApiFuture<QuerySnapshot> future = db.collection(JOBS_COLLECTION).get();
                List<QueryDocumentSnapshot> documents = future.get().getDocuments();

                for (QueryDocumentSnapshot doc : documents) {
                    Job job = mapDocumentToJob(doc);
                    job.setDescriptionPreview(buildDescriptionPreview(job.getDescription()));
                    loadedJobs.add(job);
                }
                jobManager.replaceAll(loadedJobs);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while loading jobs from Firestore.", ex);
            } catch (ExecutionException ex) {
                log.error("Failed to fetch jobs from Firestore", ex);
                throw new RuntimeException("Could not load jobs from Firestore: " + ex.getMessage(), ex);
            }
        } else {
            loadedJobs.addAll(jobManager.getAll());
            for (Job job : loadedJobs) {
                job.setDescriptionPreview(buildDescriptionPreview(job.getDescription()));
            }
        }

        // Sort newest postedAt first so recent jobs appear cleanly at the top
        loadedJobs.sort(Comparator.comparing(
                job -> job.getPostedAt() != null ? job.getPostedAt() : "",
                Comparator.reverseOrder()));
        return loadedJobs;
    }

    /**
     * Returns all jobs annotated with whether the given student has already applied.
     */
    public List<Job> getAllJobs(Set<String> appliedJobIds) {
        ArrayList<Job> jobs = loadJobs();
        return annotateAppliedFlag(jobs, appliedJobIds);
    }

    /**
     * Returns the latest 'limit' opportunities for the Dashboard.
     */
    public List<Job> getRecentJobs(int limit, Set<String> appliedJobIds) {
        ArrayList<Job> jobs = loadJobs();
        int endIndex = Math.min(limit, jobs.size());
        List<Job> recent = new ArrayList<>(jobs.subList(0, endIndex));
        return annotateAppliedFlag(recent, appliedJobIds);
    }

    /**
     * Searches jobs by title/company keyword and filters by JobType enum.
     *
     * // ADVANCED JAVA CONCEPT: String Handling
     * Uses trim(), toLowerCase(), toUpperCase(), equalsIgnoreCase(), contains(), and substring()
     * for clean, case-insensitive searching and preview formatting.
     *
     * // ADVANCED JAVA CONCEPT: Generics
     * Passes a Predicate<Job> lambda into DataManager<Job>.filter(...).
     */
    public List<Job> searchJobs(String rawQuery, String rawType, Set<String> appliedJobIds) {
        // Refresh cache from Firestore (or read current demo list)
        loadJobs();

        // String Handling: trim() and toLowerCase()
        String keyword = (rawQuery != null) ? rawQuery.trim().toLowerCase() : "";

        // String Handling: trim(), toUpperCase(), equalsIgnoreCase() inside JobType.fromString()
        String typeText = (rawType != null) ? rawType.trim() : "";
        JobType filterType = null;
        if (!typeText.isEmpty() && !typeText.equalsIgnoreCase("ALL")) {
            // Validates against enum constants (throws IllegalArgumentException if invalid)
            filterType = JobType.fromString(typeText.toUpperCase());
        }

        final JobType selectedType = filterType;

        // Generics + Predicate<Job> filtering using DataManager<Job>
        List<Job> matched = jobManager.filter(job -> {
            // 1. Check job type enum filter
            if (selectedType != null && job.getJobType() != selectedType) {
                return false;
            }

            // 2. If keyword is blank, match all jobs of the selected type
            if (keyword.isEmpty()) {
                return true;
            }

            // 3. String Handling: toLowerCase() and contains() on title, company, location, and skills
            String title = (job.getTitle() != null) ? job.getTitle().toLowerCase() : "";
            String company = (job.getCompany() != null) ? job.getCompany().toLowerCase() : "";
            String location = (job.getLocation() != null) ? job.getLocation().toLowerCase() : "";

            boolean matchesText = title.contains(keyword)
                    || company.contains(keyword)
                    || location.contains(keyword);

            if (!matchesText && job.getSkills() != null) {
                for (String skill : job.getSkills()) {
                    if (skill != null && skill.toLowerCase().contains(keyword)) {
                        matchesText = true;
                        break;
                    }
                }
            }
            return matchesText;
        });

        // Sort newest first and add truncated description preview using substring()
        matched.sort(Comparator.comparing(
                job -> job.getPostedAt() != null ? job.getPostedAt() : "",
                Comparator.reverseOrder()));

        for (Job job : matched) {
            job.setDescriptionPreview(buildDescriptionPreview(job.getDescription()));
        }

        return annotateAppliedFlag(matched, appliedJobIds);
    }

    /**
     * Finds a single job by ID or throws ResourceNotFoundException.
     */
    public Job getJobById(String jobId) {
        if (firebaseConfig.isFirebaseReady()) {
            try {
                Firestore db = firebaseConfig.getFirestore();
                String validJobId = Objects.requireNonNull(jobId, "Job ID must not be null.");
                DocumentSnapshot doc = db.collection(JOBS_COLLECTION).document(validJobId).get().get();
                if (!doc.exists()) {
                    throw new ResourceNotFoundException("Job not found with ID: " + jobId);
                }
                Job job = mapDocumentToJob(doc);
                job.setDescriptionPreview(buildDescriptionPreview(job.getDescription()));
                jobManager.add(job);
                return job;
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while fetching job.", ex);
            } catch (ExecutionException ex) {
                throw new RuntimeException("Error fetching job from Firestore: " + ex.getMessage(), ex);
            }
        }

        return jobManager.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + jobId));
    }

    /**
     * Saves or updates a job in Firestore (when enabled) and in DataManager<Job>.
     */
    public void saveJob(Job job) {
        job.setDescriptionPreview(buildDescriptionPreview(job.getDescription()));
        jobManager.add(job);

        if (firebaseConfig.isFirebaseReady()) {
            try {
                Firestore db = firebaseConfig.getFirestore();
                String validJobId = Objects.requireNonNull(job.getId(), "Job ID must not be null.");
                Map<String, Object> jobData = Objects.requireNonNull(toFirestoreMap(job), "Job data must not be null.");
                db.collection(JOBS_COLLECTION).document(validJobId).set(jobData).get();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while saving job.", ex);
            } catch (ExecutionException ex) {
                throw new RuntimeException("Failed to save job to Firestore: " + ex.getMessage(), ex);
            }
        }
    }

    /**
     * Returns true if no jobs exist yet (used by DataSeeder on startup).
     */
    public boolean isJobsCollectionEmpty() {
        return loadJobs().isEmpty();
    }

    /**
     * Returns total number of jobs available.
     */
    public int getTotalJobCount() {
        return loadJobs().size();
    }

    /**
     * Calculates total remaining open vacancies across all jobs.
     *
     * // ADVANCED JAVA CONCEPT: Autoboxing and Unboxing
     * Unboxes each job's Integer vacancies to primitive int for addition.
     */
    public int getTotalOpenVacancies() {
        ArrayList<Job> jobs = loadJobs();
        int sum = 0;
        for (Job job : jobs) {
            Integer v = job.getVacancies();
            if (v != null && v > 0) { // Unboxing Integer -> int
                sum += v; // Unboxing Integer -> int
            }
        }
        return sum;
    }

    /**
     * Truncates a long description to a clean preview using String.substring().
     *
     * // ADVANCED JAVA CONCEPT: String Handling (trim, substring)
     */
    public String buildDescriptionPreview(String description) {
        if (description == null) {
            return "";
        }
        String trimmed = description.trim();
        if (trimmed.length() <= PREVIEW_MAX_LENGTH) {
            return trimmed;
        }
        String shortened = trimmed.substring(0, PREVIEW_MAX_LENGTH);
        int lastSpace = shortened.lastIndexOf(' ');
        if (lastSpace > 60) {
            shortened = shortened.substring(0, lastSpace);
        }
        return shortened.trim() + "...";
    }

    private List<Job> annotateAppliedFlag(List<Job> source, Set<String> appliedJobIds) {
        List<Job> copyList = new ArrayList<>();
        for (Job job : source) {
            Job copy = new Job(
                    job.getId(),
                    job.getTitle(),
                    job.getCompany(),
                    job.getLocation(),
                    job.getJobType(),
                    job.getSkills(),
                    job.getStipend(),
                    job.getVacancies() != null ? job.getVacancies() : 0, // Unboxing
                    job.getDescription(),
                    job.getPostedAt()
            );
            copy.setApplicationCount(job.getApplicationCount());
            copy.setDescriptionPreview(buildDescriptionPreview(job.getDescription()));
            copy.setAlreadyApplied(appliedJobIds != null && appliedJobIds.contains(job.getId()));
            copyList.add(copy);
        }
        return copyList;
    }

    private Job mapDocumentToJob(DocumentSnapshot doc) {
        Job job = new Job();
        String docId = doc.getString("id");
        job.setId(docId != null ? docId : doc.getId());
        job.setTitle(doc.getString("title"));
        job.setCompany(doc.getString("company"));
        job.setLocation(doc.getString("location"));

        String rawType = doc.getString("jobType");
        job.setJobType(rawType != null ? JobType.fromString(rawType) : JobType.INTERNSHIP);

        @SuppressWarnings("unchecked")
        List<String> skills = (List<String>) doc.get("skills");
        job.setSkills(skills != null ? skills : new ArrayList<>());

        job.setStipend(doc.getString("stipend"));

        // Firestore stores numbers as Long; convert to Integer (autoboxing)
        Long vacanciesLong = doc.getLong("vacancies");
        int primitiveVacancies = (vacanciesLong != null) ? vacanciesLong.intValue() : 0;
        job.setVacancies(primitiveVacancies); // Autoboxing int -> Integer

        Long countLong = doc.getLong("applicationCount");
        int primitiveCount = (countLong != null) ? countLong.intValue() : 0;
        job.setApplicationCount(primitiveCount); // Autoboxing int -> Integer

        job.setDescription(doc.getString("description"));
        job.setPostedAt(doc.getString("postedAt"));
        return job;
    }

    private Map<String, Object> toFirestoreMap(Job job) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", job.getId());
        data.put("title", job.getTitle());
        data.put("company", job.getCompany());
        data.put("location", job.getLocation());
        data.put("jobType", job.getJobType() != null ? job.getJobType().name() : JobType.INTERNSHIP.name());
        data.put("skills", job.getSkills());
        data.put("stipend", job.getStipend());
        data.put("vacancies", job.getVacancies());
        data.put("applicationCount", job.getApplicationCount());
        data.put("description", job.getDescription());
        data.put("postedAt", job.getPostedAt());
        return data;
    }
}
