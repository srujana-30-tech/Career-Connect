# Advanced Java Concepts in Career Connect

This document maps all five mandatory Advanced Java concepts used in **Career Connect** to the exact source files, classes, and viva-ready explanations. Every usage in the backend is marked with the comment `// ADVANCED JAVA CONCEPT: <name>`.

---

## 1. Enum (`JobType`)

- **File:** `backend/src/main/java/com/careerconnect/model/JobType.java`
- **Also used in:** `model/Job.java`, `service/JobService.java`, `config/DataSeeder.java`
- **Implementation:**
  Defines the fixed constants `INTERNSHIP`, `FULL_TIME`, `PART_TIME`, and `REMOTE`, each with a human-readable `displayName`. Includes a `fromString(String value)` helper that validates query parameters against the enum constants and throws an `IllegalArgumentException` for invalid values.
- **Viva explanation:**
  "Instead of storing job types as plain `String` values where typos like `'intrenship'` can sneak in, we use an `enum`. It gives compile-time type safety, clean validation in our search API, and a fixed list of allowed values."

---

## 2. Autoboxing and Unboxing

- **Files:**
  - `backend/src/main/java/com/careerconnect/model/Job.java`
  - `backend/src/main/java/com/careerconnect/model/StatsResponse.java`
  - `backend/src/main/java/com/careerconnect/service/JobService.java`
  - `backend/src/main/java/com/careerconnect/service/ApplicationService.java`
- **Implementation:**
  `Job` stores `Integer vacancies` and `Integer applicationCount` as wrapper objects rather than primitives.
  - **Autoboxing (primitive → wrapper):** In the `Job` constructor and `recordApplication()`, primitive `int` results like `currentVacancies - 1` and `currentCount + 1` are automatically boxed into `Integer`.
  - **Unboxing (wrapper → primitive):** In `hasOpenVacancies()`, `recordApplication()`, and `JobService.getTotalOpenVacancies()`, `Integer` values are unboxed to primitive `int` for arithmetic (`sum += v`) and comparisons (`primitiveVacancies > 0`).
- **Viva explanation:**
  "Java Collections and Generics only work with objects, not primitives like `int`. So we store `vacancies` and `applicationCount` as `Integer`. Java automatically converts between `int` and `Integer`—that's autoboxing (setting/incrementing) and unboxing (comparing `> 0` and subtracting `1`)."

---

## 3. String Handling

- **Files:**
  - `backend/src/main/java/com/careerconnect/service/JobService.java`
  - `backend/src/main/java/com/careerconnect/model/JobType.java`
  - `backend/src/main/java/com/careerconnect/config/FirebaseAuthFilter.java`
- **Methods used:**
  - `trim()` — removes accidental leading/trailing whitespace from search queries and job type parameters.
  - `toLowerCase()` — normalizes search keywords, titles, companies, locations, and skills for case-insensitive matching.
  - `toUpperCase()` — normalizes job type strings before converting to the `JobType` enum.
  - `equalsIgnoreCase()` — checks for `"ALL"` and matches enum names/display names ignoring case.
  - `contains()` — checks whether a job's title, company, location, or skills include the search keyword.
  - `substring()` — truncates long job descriptions to a 110-character preview (`buildDescriptionPreview`) and derives fallback display names from email addresses.
- **Viva explanation:**
  "Users type messy searches like `'  google  '` or `'internship'`. Our `JobService.searchJobs()` trims spaces, converts text to lowercase/uppercase, uses `equalsIgnoreCase()` for the filter dropdown, `contains()` for matching title/company/skills, and `substring()` to keep card descriptions neat."

---

## 4. Collection Framework (`ArrayList` & `HashMap`)

- **Files:**
  - `backend/src/main/java/com/careerconnect/service/JobService.java`
  - `backend/src/main/java/com/careerconnect/service/ApplicationService.java`
  - `backend/src/main/java/com/careerconnect/util/DataManager.java`
- **Implementation:**
  - `ArrayList<Job>` holds opportunities loaded from Firestore in `JobService.loadJobs()`, sorted by `postedAt`, iterated for stats/annotations, and searched.
  - `HashMap<String, List<Application>>` (`applicationsByStudent`) maps each `studentId` to that student's `List<Application>` in `ApplicationService`. It uses `containsKey()`, `get()`, `put()`, and iteration to retrieve applications quickly and prevent duplicate applications.
- **Viva explanation:**
  "`ArrayList<Job>` gives us a resizable, ordered list to store all jobs loaded from Firestore. `HashMap<String, List<Application>>` lets us look up a specific student's applications in average O(1) time using their `studentId` as the key, making duplicate checks and 'My Applications' fast and clean."

---

## 5. Generics (`DataManager<T>`)

- **File:** `backend/src/main/java/com/careerconnect/util/DataManager.java`
- **Used in:**
  - `JobService.java` → `private final DataManager<Job> jobManager = new DataManager<>(Job::getId);`
  - `ApplicationService.java` → `private final DataManager<Application> applicationManager = new DataManager<>(Application::getId);`
- **Implementation:**
  A reusable generic class with type parameter `<T>` providing type-safe methods:
  - `add(T item)`
  - `replaceAll(List<T> newItems)`
  - `getAll()`
  - `findById(String id)`
  - `filter(Predicate<T> predicate)`
  - `removeById(String id)`
  - `size()` and `clear()`
- **Viva explanation:**
  "Generics let us write one reusable `DataManager<T>` class that manages both `Job` and `Application` objects with full compile-time type safety. Using `Predicate<T>` in `filter()` lets services pass clean lambda expressions like `job -> job.getJobType() == selectedType` without writing separate manager classes or unsafe type casts."
