package com.careerconnect.service;

import com.careerconnect.config.FirebaseConfig;
import com.careerconnect.exception.DuplicateApplicationException;
import com.careerconnect.exception.NoVacanciesException;
import com.careerconnect.model.Application;
import com.careerconnect.model.Job;
import com.careerconnect.util.DataManager;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * Service layer for managing student applications.
 *
 * Demonstrates:
 *  - Collection Framework: HashMap<String, List<Application>> mapping studentId -> applications
 *  - Generics: DataManager<Application> for type-safe storage and Predicate filtering
 *  - Autoboxing/Unboxing: updating Job.vacancies and Job.applicationCount
 */
@Service
public class ApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ApplicationService.class);
    private static final String APPLICATIONS_COLLECTION = "applications";

    private final FirebaseConfig firebaseConfig;
    private final JobService jobService;

    // ADVANCED JAVA CONCEPT: Generics
    // Type-safe DataManager specialized for Application objects.
    private final DataManager<Application> applicationManager =
            new DataManager<>(app -> app != null ? app.getId() : null);

    // ADVANCED JAVA CONCEPT: Collection Framework (HashMap)
    // Maps each studentId (String) to the List of Application objects submitted by that student.
    private final HashMap<String, List<Application>> applicationsByStudent = new HashMap<>();

    public ApplicationService(FirebaseConfig firebaseConfig, JobService jobService) {
        this.firebaseConfig = firebaseConfig;
        this.jobService = jobService;
    }

    /**
     * Submits a new application for the authenticated student.
     * Enforces:
     *   1. Job must exist
     *   2. Student cannot apply to the same job twice
     *   3. Job must have open vacancies (> 0)
     * Reduces vacancies by 1 and increments applicationCount by 1.
     */
    public synchronized Application applyToJob(String studentId, String jobId) {
        // 1. Validate job exists
        Job job = jobService.getJobById(jobId.trim());

        // 2. Refresh this student's applications into our HashMap cache
        List<Application> studentApps = getApplicationsForStudent(studentId);

        // 3. Prevent duplicate applications by searching the student's list
        for (Application existing : studentApps) {
            if (existing.getJobId() != null && existing.getJobId().equals(job.getId())) {
                throw new DuplicateApplicationException(
                        "You have already applied for " + job.getTitle() + " at " + job.getCompany() + ".");
            }
        }

        // 4. ADVANCED JAVA CONCEPT: Autoboxing and Unboxing
        // hasOpenVacancies() unboxes Integer vacancies to primitive int and checks (vacancies > 0).
        if (!job.hasOpenVacancies()) {
            throw new NoVacanciesException(
                    "Sorry, there are no remaining vacancies for " + job.getTitle() + " at " + job.getCompany() + ".");
        }

        // 5. Decrement vacancies and increment application count (unboxing + autoboxing)
        job.recordApplication();
        jobService.saveJob(job);

        // 6. Create and store the new Application
        String appId = "app-" + UUID.randomUUID().toString().substring(0, 8);
        String appliedDate = LocalDate.now().toString(); // ISO date yyyy-MM-dd
        Application application = new Application(
                appId,
                studentId,
                job.getId(),
                job.getCompany(),
                job.getTitle(),
                appliedDate,
                "Applied"
        );

        saveApplication(application);
        return application;
    }

    /**
     * Returns all applications belonging to a specific student, sorted newest first.
     *
     * // ADVANCED JAVA CONCEPT: Collection Framework (HashMap containsKey, get, iteration)
     */
    public synchronized List<Application> getApplicationsForStudent(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return new ArrayList<>();
        }

        if (firebaseConfig.isFirebaseReady()) {
            refreshStudentApplicationsFromFirestore(studentId);
        }

        List<Application> apps;
        if (applicationsByStudent.containsKey(studentId)) {
            List<Application> cached = applicationsByStudent.get(studentId);
            apps = (cached != null) ? new ArrayList<>(cached) : new ArrayList<>();
        } else {
            apps = new ArrayList<>();
        }

        apps.sort(Comparator.comparing(
                app -> app.getAppliedDate() != null ? app.getAppliedDate() : "",
                Comparator.reverseOrder()));
        return apps;
    }

    /**
     * Returns a Set of jobIds that the given student has already applied to.
     */
    public synchronized Set<String> getAppliedJobIds(String studentId) {
        Set<String> jobIds = new HashSet<>();
        List<Application> studentApps = getApplicationsForStudent(studentId);
        for (Application app : studentApps) {
            if (app.getJobId() != null) {
                jobIds.add(app.getJobId());
            }
        }
        return jobIds;
    }

    /**
     * Filters applications for a student by status using DataManager<Application>.filter(Predicate).
     *
     * // ADVANCED JAVA CONCEPT: Generics
     */
    public synchronized List<Application> findByStatus(String studentId, String status) {
        getApplicationsForStudent(studentId);
        String normalized = (status != null) ? status.trim() : "";
        return applicationManager.filter(app ->
                studentId.equals(app.getStudentId())
                        && app.getStatus() != null
                        && app.getStatus().equalsIgnoreCase(normalized));
    }

    private void saveApplication(Application application) {
        // Save in Generic DataManager<Application>
        applicationManager.add(application);

        // Save in HashMap<String, List<Application>> using containsKey / get / put
        String studentId = application.getStudentId();
        List<Application> studentList = null;
        if (applicationsByStudent.containsKey(studentId)) {
            studentList = applicationsByStudent.get(studentId);
        }
        if (studentList == null) {
            studentList = new ArrayList<>();
            applicationsByStudent.put(studentId, studentList);
        }
        studentList.add(application);

        // Persist to Firestore when running in Firebase mode
        if (firebaseConfig.isFirebaseReady()) {
            try {
                Firestore db = firebaseConfig.getFirestore();
                Map<String, Object> data = new HashMap<>();
                data.put("id", application.getId());
                data.put("studentId", application.getStudentId());
                data.put("jobId", application.getJobId());
                data.put("company", application.getCompany());
                data.put("position", application.getPosition());
                data.put("appliedDate", application.getAppliedDate());
                data.put("status", application.getStatus());

                String appId = Objects.requireNonNull(application.getId(), "Application ID must not be null.");
                db.collection(APPLICATIONS_COLLECTION)
                        .document(appId)
                        .set(data)
                        .get();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while saving application.", ex);
            } catch (ExecutionException ex) {
                log.error("Failed to save application to Firestore", ex);
                throw new RuntimeException("Could not save application to Firestore: " + ex.getMessage(), ex);
            }
        }
    }

    private void refreshStudentApplicationsFromFirestore(String studentId) {
        try {
            Firestore db = firebaseConfig.getFirestore();
            List<QueryDocumentSnapshot> docs = db.collection(APPLICATIONS_COLLECTION)
                    .whereEqualTo("studentId", studentId)
                    .get()
                    .get()
                    .getDocuments();

            List<Application> freshList = new ArrayList<>();
            for (DocumentSnapshot doc : docs) {
                String docId = doc.getString("id");
                Application app = new Application(
                        docId != null ? docId : doc.getId(),
                        doc.getString("studentId"),
                        doc.getString("jobId"),
                        doc.getString("company"),
                        doc.getString("position"),
                        doc.getString("appliedDate"),
                        doc.getString("status")
                );
                freshList.add(app);
                applicationManager.add(app);
            }
            applicationsByStudent.put(studentId, freshList);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while loading applications.", ex);
        } catch (ExecutionException ex) {
            log.error("Failed to load applications from Firestore", ex);
            throw new RuntimeException("Could not load applications from Firestore: " + ex.getMessage(), ex);
        }
    }
}
