# Career Connect - REST API Reference

**Base URL:** `http://localhost:8080`

All `/api/**` endpoints (except `GET /api/health` and demo-only `/api/auth/**`) require a valid Bearer token:

```http
Authorization: Bearer <FIREBASE_ID_TOKEN>
```

---

## Health & Mode

### `GET /api/health` (Public)
Returns backend status and active runtime mode (`"firebase"` or `"demo"`).

```json
{
  "status": "UP",
  "app": "Career Connect",
  "mode": "firebase"
}
```

---

## Jobs

### `GET /api/jobs`
Returns all available jobs, newest first, annotated with `alreadyApplied` for the signed-in student.

### `GET /api/jobs/search?query=&type=`
Searches jobs by title, company, location, or skills and filters by `JobType` enum.
- `query` (optional): keyword string (trimmed and lowercased on backend)
- `type` (optional): `ALL`, `INTERNSHIP`, `FULL_TIME`, `PART_TIME`, `REMOTE`

Returns `400 Bad Request` if `type` is not a valid `JobType`.

### `GET /api/jobs/recent?limit=4`
Returns the latest `limit` opportunities (clamped between 1 and 8) for the Dashboard.

Sample job object:
```json
{
  "id": "job-001",
  "title": "Java Developer Intern",
  "company": "Infosys",
  "location": "Bengaluru, Karnataka",
  "jobType": "INTERNSHIP",
  "skills": ["Java 17", "Spring Boot", "SQL", "Git"],
  "stipend": "₹20,000 / month",
  "vacancies": 5,
  "applicationCount": 0,
  "description": "...",
  "descriptionPreview": "Work alongside Infosys enterprise engineering teams...",
  "postedAt": "2026-12-18",
  "alreadyApplied": false
}
```

---

## Applications

### `POST /api/applications`
Submits an application for the authenticated student (`studentId` comes from the verified token, never from the body). Decrements the job's `vacancies` by 1.

Request body:
```json
{
  "jobId": "job-001"
}
```

Responses:
- `201 Created`: returns created `Application`
- `400 Bad Request`: missing `jobId` or 0 vacancies remaining
- `401 Unauthorized`: missing or invalid Bearer token
- `404 Not Found`: job does not exist
- `409 Conflict`: student already applied to this job

### `GET /api/applications/my`
Returns all applications submitted by the signed-in student, newest first.

```json
[
  {
    "id": "app-1a2b3c4d",
    "studentId": "firebase-uid-here",
    "jobId": "job-001",
    "company": "Infosys",
    "position": "Java Developer Intern",
    "appliedDate": "2026-12-19",
    "status": "Applied"
  }
]
```

---

## Dashboard Stats

### `GET /api/stats`
```json
{
  "totalJobs": 8,
  "totalApplications": 2,
  "openVacancies": 31
}
```

---

## Error Format (`@ControllerAdvice`)
All errors return a consistent JSON structure:
```json
{
  "status": 409,
  "error": "Conflict",
  "message": "You have already applied for Java Developer Intern at Infosys.",
  "timestamp": "2026-12-19T15:10:00Z"
}
```
