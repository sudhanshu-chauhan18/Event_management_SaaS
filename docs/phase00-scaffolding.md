# Phase 0 — Project scaffolding

**Goal:** stand up a working full-stack skeleton — a Spring Boot API that boots
and serves a health endpoint, a React app, local file serving, shared error
handling, and the project conventions every later phase builds on.

This phase ships no business features; it removes all the setup risk so Phases
1–11 are pure feature work.

---

## 1. What was created

### Backend (`backend/`)
Generated from Spring Initializr (Maven, Java 21) with starters: Web, Data JPA,
Security, Validation, MySQL driver, Mail, Lombok, plus JWT (jjwt) and ZXing
(QR codes) added manually.

Key files:

| File | Purpose |
|------|---------|
| `pom.xml` | Pinned to **Spring Boot 3.4.1**; Lombok pinned to **1.18.48** (JDK 25 compatibility); JWT + ZXing + H2 added. |
| `application.properties` | All config is env-driven (`${VAR:default}`): MySQL datasource, file-upload limits, JWT, mail, admin seed. |
| `application-dev.properties` | `dev` profile = in-memory **H2**, so the app runs with no MySQL installed. |
| `config/WebConfig.java` | CORS (allows the React dev origin) + serves uploaded files at `/uploads/**`. |
| `config/SecurityConfig.java` | **Temporary** permit-all chain + the `BCryptPasswordEncoder` bean. Replaced by real JWT security in Phase 1. |
| `common/exception/*` | `ApiException` + typed subclasses (`ResourceNotFound`, `BadRequest`, `Forbidden`) and a `GlobalExceptionHandler`. |
| `common/dto/ApiError.java` | One consistent JSON error shape for the whole API. |
| `web/HealthController.java` | `GET /api/health` → `{status:UP,...}`. |

### Frontend (`frontend/`)
React + Vite. Dependencies installed: `react-router-dom`, `axios`,
`tailwindcss` v4 (+ `@tailwindcss/vite`), `recharts`. Wired up in Phase 1.

### Root
`.gitignore`, `.env.example` (every variable documented), `README.md`, and this
`docs/` folder.

---

## 2. Key decisions & the reasoning (for the interview)

- **Why Spring Boot 3.4 instead of the newest 4.2?** The newest release pulls in
  Spring Security 7 / Framework 7 with DSL changes. 3.4 (+ Security 6) is the
  widely-documented, stable baseline — easier to reason about and explain. It
  still runs on JDK 25.
- **Why env-driven config with defaults?** The app boots out of the box for a
  reviewer, yet every secret can be overridden from `.env` — and no secret is
  committed (`.gitignore` excludes `.env`).
- **Why an H2 `dev` profile?** A reviewer without MySQL can still run the whole
  app with one flag. MySQL remains the real/default database.
- **Why a global error handler now?** So every later endpoint returns the same
  predictable `ApiError` JSON, and the React client has one error shape to render.
- **Why serve uploads through the backend?** Phase-3/4 media (logos, banners) are
  stored on disk and must be publicly viewable on the landing page; a resource
  handler exposes them at a clean `/uploads/...` URL.

---

## 3. How to verify this phase

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
# in another terminal:
curl http://localhost:8080/api/health
# -> {"status":"UP","service":"event-platform-api","time":"..."}
```

---

## 4. A note on JDK 25 + Lombok

The first build failed with
`com.sun.tools.javac.code.TypeTag :: UNKNOWN`. Cause: Lombok 1.18.36 (managed by
Boot 3.4.1) predates JDK 25 and can't read its compiler internals. Fix: pin
`<lombok.version>1.18.48</lombok.version>` in `pom.xml`. This is a common
"bleeding-edge JDK" gotcha worth knowing.
