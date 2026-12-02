# DietCare Portal

Spring Boot site for doctors and patients to share a **3-month diet**, compare it with the previous plan, and track whether the patient is following it.

## Run

```bash
.\mvnw.cmd spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

## Demo logins

| Role | ID | Password |
| --- | --- | --- |
| Doctor | `DOC1001` | `doctor123` |
| Patient | `PAT2001` | `patient123` |

## What it includes

- Register / login for doctors (ID, name, contact) and patients (ID, name, linked doctor)
- Doctor dashboard with follow status for each patient
- 90-day diet assignment with previous-vs-new comparison
- Patient dashboard to view the diet and mark each day followed / not followed
