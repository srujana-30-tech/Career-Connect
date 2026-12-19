package com.careerconnect.config;

import com.careerconnect.model.Job;
import com.careerconnect.model.JobType;
import com.careerconnect.service.JobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the 8 initial career opportunities into Firestore (or demo store)
 * on first startup if the "jobs" collection is empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final JobService jobService;

    public DataSeeder(JobService jobService) {
        this.jobService = jobService;
    }

    @Override
    public void run(String... args) {
        if (!jobService.isJobsCollectionEmpty()) {
            log.info("Jobs collection already populated. Skipping DataSeeder.");
            return;
        }

        List<Job> initialJobs = List.of(
                new Job(
                        "job-001",
                        "Java Developer Intern",
                        "Infosys",
                        "Bengaluru, Karnataka",
                        JobType.INTERNSHIP,
                        List.of("Java 17", "Spring Boot", "SQL", "Git"),
                        "₹20,000 / month",
                        5,
                        "Work alongside Infosys enterprise engineering teams to build scalable REST APIs using Java 17 and Spring Boot, write clean unit tests, and collaborate in Agile sprints.",
                        "2026-12-18"
                ),
                new Job(
                        "job-002",
                        "AI/ML Intern",
                        "Google",
                        "Hyderabad, Telangana",
                        JobType.INTERNSHIP,
                        List.of("Python", "TensorFlow", "Machine Learning", "DSA"),
                        "₹60,000 / month",
                        3,
                        "Join Google's applied ML engineering group to prototype deep learning models, evaluate model quality on large datasets, and ship production inference improvements.",
                        "2026-12-17"
                ),
                new Job(
                        "job-003",
                        "Web Development Intern",
                        "TCS",
                        "Mumbai, Maharashtra (Remote)",
                        JobType.REMOTE,
                        List.of("HTML5", "CSS3", "JavaScript", "REST API"),
                        "₹15,000 / month",
                        6,
                        "Design and develop responsive web portals for TCS digital clients using semantic HTML5, modern CSS layouts, and modular ES6 JavaScript with RESTful backend integration.",
                        "2026-12-16"
                ),
                new Job(
                        "job-004",
                        "Data Analyst Intern",
                        "Deloitte",
                        "Pune, Maharashtra",
                        JobType.PART_TIME,
                        List.of("SQL", "Excel", "Power BI", "Python"),
                        "₹25,000 / month",
                        4,
                        "Assist Deloitte consulting teams with data cleaning, KPI dashboarding in Power BI, and exploratory analysis to turn raw business records into clear executive insights.",
                        "2026-12-15"
                ),
                new Job(
                        "job-005",
                        "Software Engineer",
                        "Microsoft",
                        "Bengaluru, Karnataka",
                        JobType.FULL_TIME,
                        List.of("Java", "System Design", "Azure", "Algorithms"),
                        "₹18 LPA",
                        4,
                        "Build reliable cloud services and developer tools at Microsoft. Own features end-to-end from design reviews and coding to telemetry, performance tuning, and global rollout.",
                        "2026-12-14"
                ),
                new Job(
                        "job-006",
                        "UI/UX Design Intern",
                        "Adobe",
                        "Noida, Uttar Pradesh (Remote)",
                        JobType.REMOTE,
                        List.of("Figma", "Wireframing", "Prototyping", "Design Systems"),
                        "₹45,000 / month",
                        3,
                        "Partner with product managers and frontend engineers at Adobe to craft intuitive user flows, accessible component libraries, and interactive prototypes for creative tools.",
                        "2026-12-13"
                ),
                new Job(
                        "job-007",
                        "Python Developer Intern",
                        "Wipro",
                        "Chennai, Tamil Nadu",
                        JobType.INTERNSHIP,
                        List.of("Python", "Django", "PostgreSQL", "Linux"),
                        "₹18,000 / month",
                        7,
                        "Develop automation scripts, internal backend services, and database migrations using Python and Django while learning production deployment and code review practices.",
                        "2026-12-12"
                ),
                new Job(
                        "job-008",
                        "Cloud Computing Intern",
                        "Amazon",
                        "Hyderabad, Telangana",
                        JobType.PART_TIME,
                        List.of("AWS", "Docker", "Networking", "CI/CD"),
                        "₹50,000 / month",
                        1,
                        "Support AWS infrastructure engineering tasks including containerizing microservices, configuring IAM least-privilege policies, monitoring uptime, and automating deployments.",
                        "2026-12-11"
                )
        );

        for (Job job : initialJobs) {
            jobService.saveJob(job);
        }

        log.info("Seeded {} initial career opportunities.", initialJobs.size());
    }
}
