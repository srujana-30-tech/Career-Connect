# 1. Career Connect

**Career Connect** is a student-focused full-stack job and internship portal built with **Java 17**, **Spring Boot**, **Firebase Authentication**, **Cloud Firestore**, and a responsive vanilla **HTML5 / CSS3 / ES6 JavaScript** frontend.

> **This project is developed as an academic mini project for educational and assignment purposes.** (Advanced Java FA2)

---

## 2. Project Overview

Career Connect helps students discover jobs and internships, search and filter opportunities by category and keywords, submit applications with one click, and track application status in real time.

The backend exposes a secured Spring Boot REST API verified with Firebase ID tokens and connected to Cloud Firestore via the Firebase Admin SDK. It also meaningfully demonstrates five core Advanced Java concepts: **Enum**, **Autoboxing & Unboxing**, **String Handling**, **Collection Framework**, and **Generics**.

---

## 3. Problem Statement

Engineering students often struggle to find verified campus-relevant jobs and internships across scattered spreadsheets, group chats, and job boards. Without a centralized tracker, students lose track of where they have applied, accidentally submit duplicate applications, or apply to positions that have already closed.

---

## 4. Objectives

- Provide a single, clean, distraction-free portal where students can explore curated jobs and internships.
- Offer fast search and category filtering using strongly typed Java enums and string handling.
- Enforce secure authentication via Firebase Authentication (Email/Password and Google Sign-In) with server-side ID token verification.
- Persist opportunities, user profiles, and student applications in Cloud Firestore.
- Prevent duplicate applications and over-application by decrementing open vacancies automatically on the backend.
- Demonstrate core Advanced Java concepts cleanly and maintainably for academic evaluation.

---

## 5. Key Features

- **Authentication (Email/Password & Google Sign-In):** Centered login/signup screen with client-side validation and Firebase Authentication.
- **Dashboard:** Personalized greeting (`Welcome to Career Connect, <name>`), live stat cards (Available Opportunities, My Applications, Open Vacancies), and the 4 most recently added opportunities.
- **Explore Opportunities:** Responsive card grid displaying Job Title, Company, Location, Job Type badge, Required Skills chips, Stipend/Salary, truncated Description Preview, Remaining Vacancies, and an **Apply Now** button.
- **Search & Filter:** Keyword search across job title, company, location, and skills combined with a `JobType` filter dropdown (`All`, `INTERNSHIP`, `FULL_TIME`, `PART_TIME`, `REMOTE`) and a friendly empty state.
- **One-Click Apply & Vacancy Tracking:** Disables the button as **Applied** if already submitted or **Closed** when vacancies reach `0`, decrements vacancies by `1`, and displays toast notifications.
- **Duplicate Application Prevention:** Enforced in both the UI and backend (`409 Conflict` JSON error).
- **My Applications:** Responsive status table listing Company, Position, Application Date, and color-coded status badges (`Applied`, `Under Review`, `Shortlisted`, `Rejected`), plus an empty state.
- **About View:** Project summary and overview of all five Advanced Java concepts implemented.
- **Automatic Data Seeding:** `DataSeeder` automatically populates 8 Indian tech opportunities into Firestore on first startup if the `jobs` collection is empty.
- **Optional Local Demo Mode:** Explicit offline mode (`--careerconnect.mode=demo`) using in-memory Java Collections for demos without live Firebase access.
- **Responsive Design:** Light-theme emerald palette with a collapsible hamburger sidebar on mobile devices.

---

## 6. Technologies Used

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, Vanilla JavaScript (ES6 Modules), Inter (Google Fonts), Lucide Icons |
| Backend | Java 17 (compatible with JDK 25), Spring Boot 3.4.5, Apache Maven |
| Validation & Error Handling | Jakarta Bean Validation (`@Valid`, `@NotBlank`), `@ControllerAdvice` |
| Database | Google Firebase Cloud Firestore (via Firebase Admin SDK for Java `9.4.3`) |
| Authentication | Firebase Authentication (Email/Password + Google Sign-In) + Server-Side ID Token Verification |
| Security Rules | Cloud Firestore Security Rules (`firestore.rules`) |

---

## 7. System Architecture

```text
┌──────────────────────────────┐        Authorization: Bearer <ID Token>        ┌──────────────────────────────┐
│          Frontend            │ ─────────────────────────────────────────────► │      Spring Boot Backend     │
│  HTML5 / CSS3 / ES6 Modules  │                                                │   (http://localhost:8080)    │
│   (http://localhost:5500)    │ ◄───────────────────────────────────────────── │                              │
│                              │              JSON Responses / Errors           │  FirebaseAuthFilter          │
│  • Firebase Web SDK v10      │                                                │  Controller Layer            │
│    (Email/Pass & Google)     │                                                │  Service Layer               │
└──────────────┬───────────────┘                                                │  DataManager<T> (Generics)   │
               │                                                                └──────────────┬───────────────┘
               │ Sign-in & get ID token                                                        │ Firebase Admin SDK
               ▼                                                                               ▼
┌──────────────────────────────┐                                                ┌──────────────────────────────┐
│   Firebase Authentication    │                                                │       Cloud Firestore        │
│   (Issues verified ID JWT)   │                                                │  jobs | applications | users │
└──────────────────────────────┘                                                └──────────────────────────────┘
```

Backend layers follow a clean, beginner-friendly separation:
- **Controller layer:** Handles HTTP routes, query params, request validation, and status codes.
- **Service layer:** Contains business logic, search/filtering, duplicate checks, vacancy updates, and Firestore operations.
- **Model layer:** Plain Java objects (`Job`, `JobType`, `Application`, `UserProfile`, DTOs).
- **Config / Exception / Util layers:** Security filter, CORS, Firebase initialization, data seeding, `@ControllerAdvice` handler, and generic `DataManager<T>`.

---

## 8. Frontend Description

Located in `frontend/`:
- **`login.html` & `js/login.js`:** Centered authentication card with Log In / Sign Up tabs, inline validation, error alerts, Google Sign-In button, and mode status banner.
- **`index.html` & `js/app.js`:** Authenticated SPA shell with a fixed left sidebar, sticky top navigation bar (quick search, user avatar/name, Logout), and four views: Dashboard, Explore Opportunities, My Applications, and About.
- **`css/styles.css`:** Strict light-theme design system using CSS variables (`#F8FAF7` background, `#059669` primary, `#D1FAE5` secondary, `#FFFFFF` cards, `#064E3B` headings, `#64748B` body text, `#D1D5DB` borders), 8px spacing scale, loading skeletons, toast notifications, and responsive mobile drawer.
- **`js/api.js`:** Centralized `fetch` wrapper attaching `Authorization: Bearer <token>` and parsing structured JSON errors.
- **`js/auth.js`:** Manages Firebase Auth (Web SDK v10 ES modules) and explicit backend demo-mode auth when `GET /api/health` reports `demo`.
- **`js/ui.js`:** Safe HTML escaping, badge styling, date formatting, skeleton loaders, toast notifications, and opportunity card rendering.
- **`js/firebase-config.js` & `js/firebase-config.example.js`:** Firebase Web App configuration and template.
- **`assets/logo.svg`:** Vector brand mark.

---

## 9. Backend Description

Located in `backend/src/main/java/com/careerconnect/`:
- **`CareerConnectApplication.java`:** Spring Boot entry point.
- **`config/`:**
  - `FirebaseConfig.java` — Initializes the Firebase Admin SDK from `serviceAccountKey.json` (or `GOOGLE_APPLICATION_CREDENTIALS`) when running in default `firebase` mode.
  - `FirebaseAuthFilter.java` — `OncePerRequestFilter` verifying Bearer tokens on all protected `/api/**` routes.
  - `AuthContext.java` — Retrieves the verified `UserProfile` / `uid` from the current request.
  - `CorsConfig.java` — Enables CORS for configured local frontend origins.
  - `DataSeeder.java` — Seeds 8 initial Indian tech opportunities on first startup if `jobs` is empty.
  - `DemoAuthService.java` — Active **only** when `careerconnect.mode=demo` is explicitly enabled.
- **`controller/`:** `JobController`, `ApplicationController`, `StatsController`, `HealthController`, and demo-only `DemoAuthController`.
- **`service/`:** `JobService`, `ApplicationService`, and `UserService`.
- **`model/`:** `JobType` (Enum), `Job`, `Application`, `UserProfile`, `ApplyRequest`, `StatsResponse`, `ErrorResponse`.
- **`util/`:** `DataManager<T>` generic container with `Predicate<T>` filtering.
- **`exception/`:** `GlobalExceptionHandler` (`@ControllerAdvice`) and custom exceptions (`ResourceNotFoundException`, `DuplicateApplicationException`, `NoVacanciesException`, `InvalidRequestException`, `UnauthorizedException`).

### Mandatory Advanced Java Concepts Demonstrated
Full documentation with viva explanations is available in [`docs/ADVANCED_JAVA_CONCEPTS.md`](docs/ADVANCED_JAVA_CONCEPTS.md).

1. **Enum** — `JobType` (`INTERNSHIP`, `FULL_TIME`, `PART_TIME`, `REMOTE`) in `model/JobType.java`.
2. **Autoboxing & Unboxing** — `Integer vacancies` and `Integer applicationCount` in `model/Job.java` and `service/JobService.java`.
3. **String Handling** — `trim()`, `toLowerCase()`, `toUpperCase()`, `equalsIgnoreCase()`, `contains()`, and `substring()` in `service/JobService.java` and `model/JobType.java`.
4. **Collection Framework** — `ArrayList<Job>` and `HashMap<String, List<Application>>` in `service/JobService.java` and `service/ApplicationService.java`.
5. **Generics** — `DataManager<T>` (`add`, `getAll`, `findById`, `filter(Predicate<T>)`) in `util/DataManager.java`.

---

## 10. Firebase Integration

Career Connect connects to Firebase in two places:
- **Frontend:** Uses the Firebase Web SDK (v10 ES modules) for Email/Password and Google authentication.
- **Backend:** Uses the **Firebase Admin SDK for Java** (`com.google.firebase:firebase-admin:9.4.3`) to verify incoming Firebase ID tokens and perform all reads/writes against Cloud Firestore.

> **Important Security Note:**
> - Firebase Admin SDK credentials must be downloaded separately from your Firebase Console.
> - `backend/src/main/resources/serviceAccountKey.json` must remain **local only** and must **never** be committed to GitHub.
> - Each user/developer must configure their own Firebase credentials before running the application in Firebase mode.
> - `firestore.rules` blocks all direct client writes so every mutation passes through Spring Boot validation.

---

## 11. Firebase Authentication

- Supported sign-in providers: **Email/Password** and **Google Sign-In**.
- On every API request, the frontend attaches the user's Firebase ID token:
  ```http
  Authorization: Bearer <FIREBASE_ID_TOKEN>
  ```
- `FirebaseAuthFilter` verifies the token via `FirebaseAuth.getInstance().verifyIdToken(token)`.
- The backend **never** trusts a `studentId` supplied in a request body — it always extracts the authenticated `uid` from the verified token.
- Unauthenticated or invalid requests receive `401 Unauthorized` with a structured JSON error payload.

---

## 12. Cloud Firestore Database

All application data is persisted in **Cloud Firestore** through `FirestoreClient.getFirestore()`. Access is governed by [`firestore.rules`](firestore.rules):
- Authenticated users can **read** documents in `jobs`.
- Authenticated users can **read** only their own documents in `applications` (`resource.data.studentId == request.auth.uid`) and `users` (`request.auth.uid == userId`).
- All **writes** are denied for direct client access (`allow write: if false`) and performed securely by the Spring Boot backend via the Firebase Admin SDK.

---

## 13. Database Collections and Fields

### `jobs` collection
| Field | Type | Description |
|---|---|---|
| `id` | `string` | Unique job identifier (e.g., `job-001`) |
| `title` | `string` | Position title |
| `company` | `string` | Hiring organization |
| `location` | `string` | City/state (or Remote) |
| `jobType` | `string` | Enum constant: `INTERNSHIP`, `FULL_TIME`, `PART_TIME`, `REMOTE` |
| `skills` | `array<string>` | Required skills |
| `stipend` | `string` | Stipend or salary (e.g., `₹20,000 / month`, `₹18 LPA`) |
| `vacancies` | `number` | Remaining open seats |
| `applicationCount` | `number` | Total applications submitted |
| `description` | `string` | Full opportunity description |
| `postedAt` | `string` | ISO posting date (`YYYY-MM-DD`) |

### `applications` collection
| Field | Type | Description |
|---|---|---|
| `id` | `string` | Unique application ID (e.g., `app-1a2b3c4d`) |
| `studentId` | `string` | Verified Firebase Auth `uid` |
| `jobId` | `string` | Referenced `jobs` document ID |
| `company` | `string` | Company name |
| `position` | `string` | Applied job title |
| `appliedDate` | `string` | ISO application date (`YYYY-MM-DD`) |
| `status` | `string` | Application status (`Applied`, `Under Review`, `Shortlisted`, `Rejected`) |

### `users` collection
| Field | Type | Description |
|---|---|---|
| `uid` | `string` | Firebase Auth `uid` |
| `name` | `string` | Student display name |
| `email` | `string` | Student email address |

---

## 14. Job and Internship Management

On first run, if the `jobs` collection is empty, `DataSeeder` automatically seeds these 8 realistic opportunities:
1. Java Developer Intern — **Infosys** (Bengaluru, `INTERNSHIP`)
2. AI/ML Intern — **Google** (Hyderabad, `INTERNSHIP`)
3. Web Development Intern — **TCS** (Mumbai / Remote, `REMOTE`)
4. Data Analyst Intern — **Deloitte** (Pune, `PART_TIME`)
5. Software Engineer — **Microsoft** (Bengaluru, `FULL_TIME`)
6. UI/UX Design Intern — **Adobe** (Noida / Remote, `REMOTE`)
7. Python Developer Intern — **Wipro** (Chennai, `INTERNSHIP`)
8. Cloud Computing Intern — **Amazon** (Hyderabad, `PART_TIME`)

`JobService` loads jobs into an `ArrayList<Job>` and a generic `DataManager<Job>`, generates word-boundary description previews via `substring()`, and filters opportunities by keyword and `JobType`.

---

## 15. Student Application Management

`ApplicationService` manages student applications using both `DataManager<Application>` and `HashMap<String, List<Application>>` (keyed by `studentId`):
1. Validates the target job exists (`404 Not Found` if missing).
2. Checks the student's existing applications to prevent duplicates (`409 Conflict` if already applied).
3. Verifies `job.hasOpenVacancies()` (`400 Bad Request` if `0` vacancies remain).
4. Decrements `vacancies` by `1`, increments `applicationCount` by `1`, and saves the updated job.
5. Creates a new `Application` with status `"Applied"` and stores it in Firestore.

---

## 16. Project Folder Structure

```text
Career-Connect/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/careerconnect/
│   │       │   ├── config/          (AuthContext, CorsConfig, DataSeeder, DemoAuthService, FirebaseAuthFilter, FirebaseConfig)
│   │       │   ├── controller/      (ApplicationController, DemoAuthController, HealthController, JobController, StatsController)
│   │       │   ├── exception/       (GlobalExceptionHandler + custom exceptions)
│   │       │   ├── model/           (Application, ApplyRequest, ErrorResponse, Job, JobType, StatsResponse, UserProfile)
│   │       │   ├── service/         (ApplicationService, JobService, UserService)
│   │       │   ├── util/            (DataManager)
│   │       │   └── CareerConnectApplication.java
│   │       └── resources/
│   │           ├── application.properties
│   │           └── serviceAccountKey.json.example   (place real serviceAccountKey.json here locally; git-ignored)
│   ├── .gitignore
│   └── pom.xml
├── frontend/
│   ├── assets/
│   │   └── logo.svg
│   ├── css/
│   │   └── styles.css
│   ├── js/
│   │   ├── api.js
│   │   ├── app.js
│   │   ├── auth.js
│   │   ├── firebase-config.example.js
│   │   ├── firebase-config.js
│   │   ├── login.js
│   │   └── ui.js
│   ├── index.html
│   └── login.html
├── docs/
│   ├── screenshots/
│   ├── ADVANCED_JAVA_CONCEPTS.md
│   └── API.md
├── firestore.rules
├── .gitignore
└── README.md
```

---

## 17. Software Requirements

- **Operating System:** Windows 10/11, macOS, or Linux
- **Java JDK:** Java 17 or newer (tested with Eclipse Adoptium JDK `25.0.2` targeting release `17`)
- **Build Tool:** Apache Maven 3.9+ (tested with Apache Maven `3.10.3`)
- **Frontend Server:** Node.js (for `npx serve`) or VS Code Live Server
- **Browser:** Modern Chrome, Edge, or Firefox

---

## 18. Prerequisites

- Verify Java: `java -version`
- Verify Maven: `mvn -version`
- Verify Node.js (if using `npx serve`): `node -v`
- A Google account with access to [Firebase Console](https://console.firebase.google.com/)

---

## 19. Installation Instructions

```powershell
git clone https://github.com/srujana-30-tech/Career-Connect.git
cd Career-Connect
```

---

## 20. Firebase Setup

1. Open [Firebase Console](https://console.firebase.google.com/) and create (or select) your Firebase project.
2. **Enable Authentication:** Go to **Build → Authentication → Sign-in method** and enable **Email/Password** and **Google**.
3. **Authorized Domains:** Under **Authentication → Settings → Authorized domains**, verify `localhost` and `127.0.0.1` are listed.
4. **Enable Cloud Firestore:** Go to **Build → Firestore Database → Create database** (Production mode).
5. **Deploy Security Rules:** Copy the contents of [`firestore.rules`](firestore.rules) into **Firestore Database → Rules** and click **Publish**.
6. **Download Service Account Key:** Go to **Project Settings → Service accounts → Generate new private key**, rename it to `serviceAccountKey.json`, and place it at:
   ```text
   backend/src/main/resources/serviceAccountKey.json
   ```
   **Never commit `serviceAccountKey.json` to GitHub.** It is excluded in `.gitignore`.

---

## 21. Backend Configuration

Review `backend/src/main/resources/application.properties`:
- `server.port=8080`
- `careerconnect.mode=firebase` *(default; uses real Firebase Auth & Cloud Firestore)*
- `firebase.service-account-path=src/main/resources/serviceAccountKey.json`
- `cors.allowed-origins=...` *(includes `localhost:5500`, `127.0.0.1:5500`, `localhost:3000`, `127.0.0.1:3000`, etc.)*

To run an offline viva demo without Firebase credentials, override the mode explicitly:
```powershell
& "C:\Program Files\Apache\apache-maven-3.10.3\bin\mvn.cmd" spring-boot:run "-Dspring-boot.run.arguments=--careerconnect.mode=demo"
```

---

## 22. Frontend Configuration

Open `frontend/js/firebase-config.js` (or copy from `frontend/js/firebase-config.example.js`) and configure:
- Your Firebase Web App configuration from **Firebase Console → Project Settings → General → Your apps → Web (`</>`)**.
- `API_BASE_URL` pointing to your running Spring Boot backend (default: `"http://localhost:8080"`).

> Note: Firebase Web SDK configuration identifies your client app and is protected by Firebase Auth authorized domains and `firestore.rules`. Never place Admin SDK private keys in the frontend.

---

## 23. How to Run the Application

### Terminal 1 — Backend (Spring Boot)
```powershell
cd "E:\Java Project\career-connect\backend"
& "C:\Program Files\Apache\apache-maven-3.10.3\bin\mvn.cmd" spring-boot:run
```
*(If Maven is already on your `PATH`, you can simply run `mvn spring-boot:run`.)*

Wait until you see:
```text
Firebase Admin SDK initialized successfully.
Tomcat started on port 8080 (http) with context path '/'
```

### Terminal 2 — Frontend (ES6 Modules require HTTP)
```powershell
cd "E:\Java Project\career-connect\frontend"
npx serve -l 5500
```
*(Alternatively, open `frontend/login.html` with VS Code **Live Server**.)*

Open **`http://localhost:5500/login.html`** in your browser.

---

## 24. API Endpoints

Full request/response examples are documented in [`docs/API.md`](docs/API.md).

| Method | Endpoint | Auth Required | Description |
|---|---|---|---|
| `GET` | `/api/health` | No | Returns service status and active mode (`firebase` or `demo`) |
| `GET` | `/api/jobs` | Yes (Bearer token) | Lists all opportunities with `alreadyApplied` flag |
| `GET` | `/api/jobs/search?query=&type=` | Yes (Bearer token) | Searches by keyword and filters by `JobType` enum |
| `GET` | `/api/jobs/recent?limit=4` | Yes (Bearer token) | Returns the latest opportunities for the Dashboard |
| `POST` | `/api/applications` | Yes (Bearer token) | Applies for `{ "jobId": "..." }` (`studentId` from token) |
| `GET` | `/api/applications/my` | Yes (Bearer token) | Returns all applications submitted by the signed-in user |
| `GET` | `/api/stats` | Yes (Bearer token) | Returns `totalJobs`, `totalApplications`, and `openVacancies` |

Errors are returned by `GlobalExceptionHandler` (`@ControllerAdvice`) as consistent JSON payloads with proper HTTP status codes (`400`, `401`, `404`, `409`, `500`).

---

## 25. Screenshots

| Login / Signup | Dashboard |
|---|---|
| ![Login Page](docs/screenshots/01-login.png) | ![Dashboard](docs/screenshots/02-dashboard.png) |

| Explore Opportunities | Search Empty State |
|---|---|
| ![Explore Opportunities](docs/screenshots/03-explore.png) | ![Empty State](docs/screenshots/04-explore-empty.png) |

| Apply Flow & Toast Confirmation | My Applications |
|---|---|
| ![Applied State](docs/screenshots/05-explore-applied.png) | ![My Applications](docs/screenshots/06-my-applications.png) |

| About & Advanced Java Concepts | Mobile Responsive View |
|---|---|
| ![About Page](docs/screenshots/07-about.png) | ![Mobile Dashboard](docs/screenshots/08-mobile-dashboard.png) |

*(Screenshots were captured during local verification in explicit demo mode.)*

---

## 26. Future Enhancements

*(Planned ideas — not yet implemented)*
- Admin/Recruiter dashboard for posting, editing, and closing job listings.
- Updating application statuses (`Under Review`, `Shortlisted`, `Rejected`) through an admin interface.
- Resume upload and attachment via Firebase Cloud Storage.
- Email notifications when an application status changes.
- Pagination and advanced filtering (stipend range, location dropdown, skill tags).

---

## 27. Academic Project Information

- **Course / Assessment:** Advanced Java FA2 Mini Project
- **Statement:** This project is developed as an academic mini project for educational and assignment purposes.
- **Concept Mapping:** See [`docs/ADVANCED_JAVA_CONCEPTS.md`](docs/ADVANCED_JAVA_CONCEPTS.md)

### Quick Viva Q&A (10 Likely Questions)
1. **Why use an `enum` for `JobType` instead of `String`?** Prevents typos and enforces a fixed, type-safe set of constants (`INTERNSHIP`, `FULL_TIME`, `PART_TIME`, `REMOTE`) across models and API filtering.
2. **Where are autoboxing and unboxing used?** `Job.vacancies` and `Job.applicationCount` use `Integer`. Primitive ints are autoboxed when set/updated and unboxed during checks (`vacancies > 0`) and arithmetic (`currentVacancies - 1`).
3. **Why can't Java Collections or Generics store `int` directly?** Generics require reference types due to type erasure, so wrapper classes like `Integer` are used.
4. **Which String handling methods are used?** `trim()`, `toLowerCase()`, `toUpperCase()`, `equalsIgnoreCase()`, `contains()`, and `substring()` in `JobService` and `JobType`.
5. **Why use `ArrayList<Job>` and `HashMap<String, List<Application>>`?** `ArrayList` stores ordered opportunities loaded from Firestore; `HashMap` gives fast average `O(1)` lookup of applications by `studentId`.
6. **How does `DataManager<T>` help?** Provides a single reusable, type-safe container used by both `JobService` and `ApplicationService` without duplicating CRUD/filter logic or casting.
7. **How does `Predicate<T>` work in `filter()`?** Accepts a lambda expression returning a boolean for each item and collects only matching items.
8. **How are duplicate applications prevented?** Both in the UI (disabled **Applied** button) and backend (`DuplicateApplicationException` → HTTP `409 Conflict`).
9. **Why verify Firebase ID tokens on the backend?** Prevents clients from spoofing another user's `studentId` in request bodies.
10. **What does `@ControllerAdvice` do?** `GlobalExceptionHandler` converts exceptions into clean, consistent JSON responses with accurate HTTP status codes.

---

## 28. Author Information

- **Author:** Srujana R Pujar
- **GitHub:** [@srujana-30-tech](https://github.com/srujana-30-tech)
- **Repository:** [https://github.com/srujana-30-tech/Career-Connect](https://github.com/srujana-30-tech/Career-Connect)
