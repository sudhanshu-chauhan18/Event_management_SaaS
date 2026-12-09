# Event Management & Registration Platform

A full-stack SaaS where organizations sign up, create events, build a public
landing page for each event without writing code, collect registrations through
a custom-built form, and manage everything from a dashboard. All registrations
are free (no payment gateway).

> Take-home assignment for **Addon Shareware Private Limited**.

---

## Tech stack & why

| Layer | Choice | Why |
|-------|--------|-----|
| **Backend** | Java 21 + **Spring Boot 3.4** | Mature, strongly-typed, first-class security & validation. Spring Data JPA removes boilerplate; Spring Security gives battle-tested auth. |
| **Database** | **MySQL 8** (relational) | The domain is highly relational (orgs → events → tickets/form-fields/registrations) with clear foreign keys and integrity constraints. A relational schema models this cleanly and makes stats queries (counts, group-by) straightforward. |
| **ORM** | Spring Data JPA / Hibernate | Entity mapping + repositories; dynamic queries for search/filter. |
| **Auth** | **JWT** (stateless) + Spring Security + **BCrypt** | SPA-friendly stateless tokens; BCrypt-hashed passwords; access control enforced on the **server** (every query is scoped to the authenticated org). |
| **Frontend** | **React (Vite)** + React Router + Axios | Fast SPA dev experience; component reuse for the builder UIs. |
| **Styling** | **Tailwind CSS v4** | Rapid, consistent, responsive UI. |
| **Charts** | Recharts | Registrations-over-time chart (bonus). |
| **File storage** | Local filesystem behind a `StorageService` interface | Zero external setup; swappable for Cloudinary/S3. |
| **Email** | Spring Mail (Mailtrap SMTP) + console fallback | Works out-of-the-box without secrets; real SMTP via `.env`. |
| **QR codes** | ZXing | Downloadable ticket with QR (bonus). |

> **Why not Lombok's bundled version?** JDK 25 is installed locally; Boot's
> managed Lombok (1.18.36) can't process annotations on JDK 25, so Lombok is
> pinned to 1.18.48 in `pom.xml`. Bytecode target is Java 21 for library
> compatibility.

---

## Project structure

```
EventManagement_SaaS/
├── backend/          Spring Boot API (Maven, uses the ./mvnw wrapper)
├── frontend/         React + Vite SPA
├── docs/             Phase-by-phase functionality write-ups (how each module works)
├── .env.example      All environment variables with safe defaults
└── README.md
```

---

## Running locally

### Prerequisites
- JDK 21+ (JDK 25 works)
- Node 18+ and npm
- MySQL 8 running locally (or use the `dev` profile for in-memory H2 — no DB needed)

### 1. Backend

```bash
cd backend

# Option A — MySQL (default). Make sure MySQL is running and credentials in
# application.properties / .env are correct. The schema is auto-created.
./mvnw spring-boot:run

# Option B — No database handy? Run with in-memory H2:
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

API comes up on **http://localhost:8080**. Health check: `GET /api/health`.

> On Windows use `mvnw.cmd` instead of `./mvnw`.

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

App runs on **http://localhost:5173** and talks to the API at `http://localhost:8080`.

### Environment variables
Copy `.env.example` and adjust. Every value has a sensible default so the app
boots without any configuration.

---

## Database schema (ER)

See [docs/er-diagram.md](docs/er-diagram.md) for the entity-relationship diagram.
(Added incrementally as entities are introduced per phase.)

---

## Test credentials

| Role | Email | Password |
|------|-------|----------|
| Organization | _seeded after Phase 1_ | — |
| Platform Admin | `admin@eventplatform.local` | `Admin@12345` |

---

## Features — completed / skipped / known issues

Tracked live in [docs/status.md](docs/status.md) as phases are delivered.

---

## Assumptions

Collected in [docs/assumptions.md](docs/assumptions.md).

---

## Documentation

Each phase has a write-up in [`docs/`](docs/) explaining *how that module works*
end to end (data model, API, UI, and the reasoning) — written so the feature can
be explained and modified live.
