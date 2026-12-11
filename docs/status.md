# Status — features completed / skipped / known issues

Updated at the end of each phase.

## Completed
- **Phase 0 — Scaffolding:** Spring Boot API, `/api/health`, CORS, local upload
  serving, global error handling, H2 `dev` profile, React app, docs & env files.
- **Phase 1 — Auth:** Organization signup (with logo upload), login, logout,
  `/me`. JWT + Spring Security + BCrypt. Server-side route protection + role
  support. React auth context, protected routes, login/signup UI, reusable UI
  kit. Verified by `AuthFlowTest` (2 passing integration tests).

- **Phase 3 — Event creation (Module 3):** org-scoped event CRUD, banner/logo
  upload, React list/create/edit/detail UI. Verified by `EventOwnershipTest`
  (3 tests incl. cross-org access control).

- **Phase 4 — Landing page builder (Module 4):** template picker (Classic/Modern),
  color/font customization, hero text, 9 section types with add/edit/reorder/
  hide/delete, image uploads, and faithful preview (shared renderer). Flexible
  JSON section content. Verified by `LandingBuilderTest`.

- **Phase 5 — Registration form builder (Module 5):** per-event dynamic form —
  add/remove/reorder fields, required/optional, 10 field types (incl. file-upload
  bonus), custom options for choice fields, email/phone format + min/max length &
  range rules (bonus), default-seeded Name/Email/Phone, live preview, and the form
  auto-rendered on the landing page. Verified by `FormBuilderTest`.

- **Phase 6 — Tickets & capacity (Module 6):** per-event ticket categories (free or
  paid), optional capacity limits, server-computed availability/sold-out, active
  toggle, reorder, default-seeded General Admission, and ticket options shown on the
  landing preview. Guard rails: can't shrink capacity below issued or delete an
  issued category. Verified by `TicketCategoryTest`.

- **Phase 7 — Publishing & public link (Module 7):** publish/unpublish with an
  unguessable public slug (stable across republish), anonymous public page at
  `/e/{slug}` reusing the landing + form renderers, single assembled public payload
  (enabled sections + active tickets + form fields; owner-only fields excluded),
  copyable link in the UI. Verified by `PublishFlowTest`.

- **Phase 8 — Registration & confirmation (Module 8):** anonymous public
  registration — ticket selection, server-side form validation, **atomic** seat
  claim (no oversell), unique `REG-XXXXXXXX` code, stored answer snapshot with
  mirrored name/email/phone, **confirmation page + QR ticket (bonus)**, and a
  best-effort confirmation email (console fallback in dev). Adds Module 6 gating:
  registration window (start/end dates) + max-registrations cap, and organizer
  **Close/Reopen registrations**. Verified by `RegistrationFlowTest`.

- **Phase 9 — Event management & analytics (Modules 9 + 2):** read-only analytics
  over existing data. Per-event: participant list with search (name/email/ID) +
  ticket filter, stats (total/capacity/seats), registrations-over-time line chart,
  ticket-breakdown bars, per-registration detail view, and **CSV export** (dynamic
  columns from the form, UTF-8 BOM). Org dashboard (Module 2): totals, by-event bar
  chart, upcoming events, recent-registrations feed. Ownership-checked on every
  endpoint. Verified by `DashboardFlowTest` (2 tests).

- **Phase 10 — Admin panel (Module 10, bonus):** platform administrator, not
  org-scoped. Seeded admin account (`AdminSeeder`, idempotent, creds from
  `app.admin.*`). `/api/admin/**` gated by `ROLE_ADMIN`. Admin sees platform stats,
  all events (take down → TAKEN_DOWN / restore → DRAFT) and all orgs (deactivate →
  login blocked / reactivate; admin accounts protected). Frontend admin panel with
  Events/Organizations tabs; admins routed to `/admin`. Verified by `AdminFlowTest`
  (2 tests, incl. role gating + deactivation).

## In progress
- Core modules (1–9) + admin (10) complete. Only Phase 11 (UI/UX polish,
  cross-cutting) remains — pending your go-ahead.

## Build-order note
Dashboards (Modules 2 & 9) aggregate registrations, so they are built after the
data modules (landing/form/tickets/publishing/registration) exist — avoiding a
half-built dashboard. Every module ships, documented by its number.

## Not started
- Phase 11 — UI/UX polish (cross-cutting). See [docs/README.md](README.md).

## Test credentials
- **Admin:** `admin@eventplatform.local` / `Admin@12345` (seeded on startup;
  override via `ADMIN_EMAIL` / `ADMIN_PASSWORD`).
- **Organization:** sign up through the app (`/signup`).

## Known issues
- JWT has no refresh token (24h expiry then re-login) — intentional simplification.
- Frontend production bundle is a single chunk (~850 KB) now that Recharts is
  included — informational Vite warning only; code-splitting could be added in
  Phase 11 if desired.

## Bonus delivered so far
- Backend integration tests (rubric "tests" bonus) — 13 tests across all modules.
- Multiple landing-page templates (Classic/Modern, Phase 4).
- File-upload form field type + custom validation rules (min/max length & range, Phase 5).
- **QR-code ticket** on the confirmation page (Phase 8).
- **Registrations-over-time chart** + registrations-by-event chart (Phase 9).
- **CSV export** of participants (Phase 9).
- **Admin panel** with event moderation + org activation (Module 10, Phase 10).

## Bonus planned
- Drag-and-drop reorder; bundle code-splitting (possible Phase 11 polish).
