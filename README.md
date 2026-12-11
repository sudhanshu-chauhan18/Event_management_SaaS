# 🎟️ Event Management & Registration Platform

A full-stack SaaS where organizations sign up, create events, **build a public
landing page and registration form without writing code**, publish a shareable
link, collect registrations (with QR tickets), and manage everyone from a
dashboard — plus a platform **admin panel**. All registrations are free (no
payment gateway).

> Take-home assignment for **Addon Shareware Private Limited**.
> **Status: all 11 modules complete** ✅ — 15 backend integration tests passing,
> verified end-to-end with a live smoke test.

---

## 🎥 Demo walkthrough

A ~4-minute walkthrough of the whole platform — org signup → create an event →
landing & form builder → tickets → publish the public link → register with a QR
ticket → dashboard analytics → admin panel.

<p align="center">
  <a href="https://youtu.be/jQ43qyaIA3w">
    <img src="https://img.youtube.com/vi/jQ43qyaIA3w/maxresdefault.jpg" alt="Watch the demo walkthrough on YouTube" width="640">
  </a>
</p>

<p align="center"><b><a href="https://youtu.be/jQ43qyaIA3w">▶️ Watch the full walkthrough on YouTube »</a></b></p>

---

## Table of contents
- [Demo walkthrough](#-demo-walkthrough)
- [What it does (features)](#-what-it-does)
- [Tech stack](#-tech-stack)
- [Quick start (download & run)](#-quick-start-download--run)
- [Test credentials](#-test-credentials)
- [Project structure](#-project-structure)
- [Running the tests](#-running-the-tests)
- [API overview](#-api-overview)
- [Architecture & security highlights](#-architecture--security-highlights)
- [Documentation](#-documentation)

---

## 🚀 What it does

Each item below maps to a module in the brief. Every feature has a deep-dive
write-up in [`docs/`](docs/).

| # | Module | What you can do |
|---|--------|-----------------|
| 1 | **Auth** | Organizations sign up (with logo), log in; JWT + BCrypt; one org can never see another's data |
| 2 | **Dashboard** | Totals across all events, a registrations-by-event chart, upcoming events, recent sign-ups |
| 3 | **Event creation** | Create/edit events — date/time, in-person or online, venue/link, banner & logo |
| 4 | **Landing page builder** | Pick a template, set colors/fonts, write a hero, add/reorder/hide 9 section types, live preview |
| 5 | **Registration form builder** | Build a custom form — 10 field types (incl. file upload), required toggles, options, validation rules |
| 6 | **Tickets & capacity** | Free/paid ticket categories, optional capacity, sold/available tracking, **no overselling** |
| 7 | **Publishing** | Publish → a unique, stable, shareable public link (`/e/{slug}`); unpublish anytime |
| 8 | **Registration** | Anonymous attendees pick a ticket, fill the form, get a unique ID + **downloadable QR ticket** + email |
| 9 | **Management** | Participant list with search/filter, registrations-over-time & ticket charts, detail view, **CSV export** |
| 10 | **Admin panel** *(bonus)* | A platform admin moderates every org/event — take down/restore events, deactivate/reactivate accounts |
| 11 | **UI/UX** | Branded indigo→violet design system, split-screen auth, polished dashboard cards & charts; responsive (mobile nav), code-split for fast loads, per-page titles |

**Bonus delivered:** QR-code tickets · analytics charts · CSV export · file-upload
field + custom validation · multiple landing templates · admin panel · 15
integration tests.

---

## 🛠 Tech stack

| Layer | Choice | Why |
|-------|--------|-----|
| **Backend** | Java 21 + **Spring Boot 3.4** | Strongly-typed, first-class security & validation; Spring Data JPA removes boilerplate |
| **Database** | **MySQL 8** (prod) / **H2** (dev & tests) | The domain is highly relational (orgs → events → tickets/fields/registrations); clean FKs and easy group-by stats |
| **ORM** | Spring Data JPA / Hibernate | Entity mapping, repositories, dynamic search/filter queries |
| **Auth** | **JWT** (stateless) + Spring Security + **BCrypt** | SPA-friendly tokens; hashed passwords; access control enforced **server-side** (every query scoped to the org) |
| **Frontend** | **React 19 (Vite)** + React Router + Axios | Fast SPA, component reuse for the builder UIs |
| **Styling** | **Tailwind CSS v4** | Rapid, consistent, responsive UI |
| **Charts** | Recharts | Dashboard & registrations-over-time charts |
| **QR codes** | ZXing | Downloadable QR ticket |
| **Email** | Spring Mail (Mailtrap) + console fallback | Works with zero secrets; real SMTP via env vars |
| **File storage** | Local filesystem behind a `StorageService` | Zero external setup; swappable for S3/Cloudinary |

> **Lombok note:** JDK 25 may be installed locally; Boot's managed Lombok can't
> process annotations on JDK 25, so Lombok is pinned to 1.18.48 in `pom.xml`.
> Bytecode target is Java 21 for library compatibility.

---

## ⚡ Quick start (download & run)

### Prerequisites
- **JDK 21+** (JDK 25 works)
- **Node 18+** and **npm**
- **MySQL 8** running locally (the default database)

### 1. Get the code
```bash
git clone <your-repo-url>
cd EventManagement_SaaS
```

### 2. Tell the app your MySQL username & password  👈 *the only thing to configure*

Open this file:

```
backend/src/main/resources/application.properties
```

and set **your** MySQL login on these two lines (replace `root` / `root`):

```properties
#  v v v  YOUR MySQL USERNAME  (replace root)  v v v
spring.datasource.username=${DB_USERNAME:root}
#  v v v  YOUR MySQL PASSWORD  (replace root)  v v v
spring.datasource.password=${DB_PASSWORD:root}
```

> The value after the colon is the default. e.g. to use password `secret123`,
> change the line to `spring.datasource.password=${DB_PASSWORD:secret123}`.
> You **don't** need to create the database by hand — the app creates
> `event_platform` automatically on first run.
>
> *(Prefer environment variables? Set `DB_USERNAME` / `DB_PASSWORD` in your shell
> instead of editing the file — both are read by the placeholders above.)*

### 3. Start the backend
```bash
cd backend
./mvnw spring-boot:run
# Windows:  mvnw.cmd spring-boot:run
```
The API starts on **http://localhost:8080** (health check: `GET /api/health`),
connects to your MySQL, creates the schema, and **seeds a platform admin account
automatically** (see [Test credentials](#-test-credentials)).

<details>
<summary><b>No MySQL handy? Run zero-config with in-memory H2</b></summary>

You can try the whole app without installing a database by starting it in the
`dev` profile, which uses an in-memory H2 database (data resets on restart):

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
# Windows:  mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```
No credentials needed. This is also what the automated tests use.
</details>

### 4. Start the frontend (new terminal)
```bash
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173**. The dev server proxies `/api` and `/uploads` to
the backend on port 8080, so there's nothing else to configure.

### 5. Use it
- Open http://localhost:5173, **sign up** an organization, and build an event.
- Or log in as the **admin** to see the admin panel.

### Other environment variables (optional)
The database login above is the only thing most people change. Everything else
(JWT secret, SMTP, admin credentials, ports) has a safe default, so the app boots
out of the box. See [`.env.example`](.env.example) for the full list and how to
override them.

---

## 🔑 Test credentials

| Role | Email | Password | Notes |
|------|-------|----------|-------|
| **Platform Admin** | `admin@eventplatform.local` | `Admin@12345` | Seeded automatically on first startup (override via `ADMIN_EMAIL` / `ADMIN_PASSWORD`) |
| **Organization** | *sign up at `/signup`* | — | Creating an org is part of the normal flow |

---

## 📁 Project structure

```
EventManagement_SaaS/
├── backend/                       Spring Boot REST API (Maven wrapper: ./mvnw)
│   ├── src/main/java/com/addon/eventplatform/
│   │   ├── auth/                  Signup, login, JWT issue, /me
│   │   ├── organization/          Organization (tenant) entity + roles
│   │   ├── event/                 Event CRUD, publish/unpublish, close/reopen
│   │   ├── landing/               Landing page + sections (Module 4)
│   │   ├── form/                  Dynamic registration form builder (Module 5)
│   │   ├── ticket/                Ticket categories & capacity (Module 6)
│   │   ├── publicsite/            Anonymous public event page + registration API
│   │   ├── registration/          Registration entity, service, QR/email flow (Module 8)
│   │   ├── dashboard/             Org dashboard + per-event analytics + CSV (Modules 2 & 9)
│   │   ├── admin/                 Platform admin panel + admin seeder (Module 10)
│   │   ├── notification/          Email + QR-code services
│   │   ├── security/              JWT filter, principal, user-details, error responder
│   │   ├── storage/               Local file storage behind an interface
│   │   ├── common/                BaseEntity, JSON converter, exceptions
│   │   ├── config/                Security config, CORS, web config
│   │   └── web/                   Health endpoint
│   │   └── resources/             application.properties, application-dev.properties
│   └── src/test/java/...          15 MockMvc integration tests (one per module area)
│
├── frontend/                      React + Vite single-page app
│   └── src/
│       ├── api/                   Axios client + per-feature API modules
│       ├── components/            UI kit + form/landing/ticket renderers, layout, guards
│       ├── context/              AuthContext (session, login/logout)
│       ├── hooks/                useDocumentTitle
│       ├── pages/                auth/ · events/ · public/ · admin/ · Dashboard
│       └── App.jsx               Routing (code-split with React.lazy)
│
├── docs/                          Phase-by-phase write-ups of how each module works
│   ├── README.md                 Docs index + module→phase map
│   ├── er-diagram.md             Database schema (ER)
│   ├── status.md                 Features done / known issues / test credentials
│   ├── assumptions.md            Decisions where the brief was open-ended
│   ├── demo-script.md            Narrated demo walkthrough (every component)
│   └── phase00–phase11 *.md      One deep-dive per module
│
├── .env.example                   All environment variables with safe defaults
└── README.md                      (this file)
```

---

## 🧪 Running the tests

```bash
cd backend
./mvnw test
```
15 integration tests (MockMvc, in-memory H2, no secrets or MySQL needed) cover
auth & ownership, the form/landing/ticket builders, publishing, the full
registration + QR flow, the dashboard/CSV, and the admin panel — including
cross-organization access control (one org gets 404 on another's data) and
admin role-gating.

Frontend production build:
```bash
cd frontend
npm run build
```

---

## 🔌 API overview

All responses are JSON. Authenticated routes expect `Authorization: Bearer <token>`.

| Area | Example endpoints |
|------|-------------------|
| Auth | `POST /api/auth/signup` · `POST /api/auth/login` · `GET /api/auth/me` |
| Events | `GET/POST /api/events` · `GET/PUT/DELETE /api/events/{id}` · `POST /api/events/{id}/publish` |
| Builders | `/api/events/{id}/landing` · `/api/events/{id}/form-fields` · `/api/events/{id}/tickets` |
| Public (no auth) | `GET /api/public/events/{slug}` · `POST /api/public/events/{slug}/register` · `GET /api/public/registrations/{code}/qr` |
| Dashboard | `GET /api/dashboard` · `GET /api/events/{id}/stats` · `GET /api/events/{id}/registrations[?q=&ticketId=]` · `.../registrations/export` |
| Admin (ROLE_ADMIN) | `GET /api/admin/stats` · `/api/admin/organizations` · `/api/admin/events` · `.../{id}/takedown` · `.../{id}/deactivate` |

---

## 🧱 Architecture & security highlights

- **Server-side access control, twice.** Route rules in Spring Security *and* every
  data query scoped to the authenticated org (`getOwned(orgId, eventId)` → 404 for
  another org, never leaking existence).
- **No overselling.** A seat is claimed with an atomic conditional `UPDATE` that
  only increments when capacity allows — safe under concurrent registrations.
- **Server-side validation.** The registration form is re-validated on the server;
  the client rules are a convenience, never the source of truth.
- **Stable public links.** The public slug is permanent across unpublish/republish,
  so a shared link never breaks.
- **Resilient email.** Confirmation emails are best-effort (console fallback) and
  never roll back a valid registration.
- **Stateless JWT**, BCrypt-hashed passwords, CORS locked to the frontend origin.

---

## 📚 Documentation

Start at [`docs/README.md`](docs/README.md). Each module has a dedicated write-up
explaining **how it works end-to-end** — data model, API, UI, and the reasoning —
so any feature can be explained and modified live:

- [ER diagram](docs/er-diagram.md) · [Status](docs/status.md) · [Assumptions](docs/assumptions.md) · [Demo script](docs/demo-script.md)
- Modules: [Auth](docs/phase01-auth.md) · [Events](docs/phase03-event-creation.md) · [Landing](docs/phase04-landing-builder.md) · [Form](docs/phase05-form-builder.md) · [Tickets](docs/phase06-tickets.md) · [Publishing](docs/phase07-publishing.md) · [Registration](docs/phase08-registration.md) · [Management & analytics](docs/phase09-event-management.md) · [Admin](docs/phase10-admin-panel.md) · [UI/UX](docs/phase11-ui-ux-polish.md)
