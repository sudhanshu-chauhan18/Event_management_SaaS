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

## In progress
- Phase 5 — Dynamic registration form builder (next, pending your go-ahead).

## Build-order note
Dashboards (Modules 2 & 9) aggregate registrations, so they are built after the
data modules (landing/form/tickets/publishing/registration) exist — avoiding a
half-built dashboard. Every module ships, documented by its number.

## Not started
- Phases 4–11 (see [docs/README.md](README.md)).

## Known issues
- JWT has no refresh token (24h expiry then re-login) — intentional simplification.

## Bonus delivered so far
- Backend integration tests (rubric "tests" bonus) starting in Phase 1.

## Bonus planned
- Admin panel (Module 10), QR-code ticket, registrations-over-time chart,
  file-upload form fields, multiple landing-page templates, drag-and-drop reorder.
