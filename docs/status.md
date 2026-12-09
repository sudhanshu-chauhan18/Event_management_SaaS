# Status — features completed / skipped / known issues

Updated at the end of each phase.

## Completed
- **Phase 0 — Scaffolding:** Spring Boot API, `/api/health`, CORS, local upload
  serving, global error handling, H2 `dev` profile, React app, docs & env files.
- **Phase 1 — Auth:** Organization signup (with logo upload), login, logout,
  `/me`. JWT + Spring Security + BCrypt. Server-side route protection + role
  support. React auth context, protected routes, login/signup UI, reusable UI
  kit. Verified by `AuthFlowTest` (2 passing integration tests).

## In progress
- Phase 2 — Organization dashboard (stats).

## Not started
- Phases 3–11 (see [docs/README.md](README.md)).

## Known issues
- JWT has no refresh token (24h expiry then re-login) — intentional simplification.

## Bonus delivered so far
- Backend integration tests (rubric "tests" bonus) starting in Phase 1.

## Bonus planned
- Admin panel (Module 10), QR-code ticket, registrations-over-time chart,
  file-upload form fields, multiple landing-page templates, drag-and-drop reorder.
