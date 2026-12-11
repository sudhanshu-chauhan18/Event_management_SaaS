# Phase 10 — Admin panel (Module 10, bonus)

**Module 10 of the brief — a bonus module.** A single **platform administrator**
oversees the whole platform: every organization and every event, across all
tenants. The admin can **moderate events** (take down / restore) and **manage org
accounts** (deactivate / reactivate). This is the one area that is deliberately
**not org-scoped** — it sees everything — and it is protected by a dedicated
`ROLE_ADMIN`.

---

## 1. What the admin can do

Log in with the seeded admin account → lands on **`/admin`**:
- **Platform stats:** total organizations, active orgs, total events, published,
  total registrations.
- **Events tab:** every event across all orgs with its owner, date, status and
  registration count; **Take down** (→ `TAKEN_DOWN`, pulled from the public site)
  and **Restore** (→ `DRAFT`, handed back to the org to review/re-publish).
- **Organizations tab:** every org with event / registration tallies and status;
  **Deactivate** (the org can no longer log in) and **Reactivate**. Admin accounts
  can't be deactivated.

---

## 2. How the admin account exists

There is **no admin signup** — that would be a security hole. Instead an
`AdminSeeder` (`CommandLineRunner`) creates one admin on startup **if none
exists**, from configurable properties:

```properties
app.admin.email=${ADMIN_EMAIL:admin@eventplatform.local}
app.admin.password=${ADMIN_PASSWORD:Admin@12345}
```

The seeder is **idempotent** — it never creates a second admin and never modifies
an existing one, so changing the password in the DB (or the env) is safe. The
default credentials are the project's admin test credentials (override via env in
a real deployment).

---

## 3. Security model

- `Organization.role` is `ORGANIZATION` or `ADMIN`; the JWT carries the role and
  `OrgPrincipal` turns it into the authority `ROLE_ADMIN`.
- `SecurityConfig` gates the whole namespace: `/api/admin/** → hasRole("ADMIN")`.
  A normal org token gets **403** (verified by the test).
- `Organization.active` was already part of the model; **login rejects a
  deactivated account with 403** (that check predates this phase), so deactivating
  an org takes effect immediately.

---

## 4. API (all `ROLE_ADMIN`)

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/admin/stats` | Platform-wide counters |
| GET | `/api/admin/organizations` | All orgs + event/registration tallies |
| GET | `/api/admin/events` | All events across orgs + registration counts |
| POST | `/api/admin/events/{id}/takedown` | Status → TAKEN_DOWN |
| POST | `/api/admin/events/{id}/restore` | Status → DRAFT |
| POST | `/api/admin/organizations/{id}/deactivate` | Block login (rejects admin accounts) |
| POST | `/api/admin/organizations/{id}/activate` | Re-enable login |

Tallies use `group by` queries (`eventCountsByOrg`, `countsByAllEvents`,
`countsByAllOrgs`) joined in memory — no N+1.

---

## 5. Frontend

| File | Role |
|------|------|
| `api/admin.js` | The seven admin calls |
| `pages/admin/AdminPanel.jsx` | Stats + Events/Organizations tabs with the moderation actions |
| `components/ProtectedRoute.jsx` | Already supported a `role` prop — reused to gate `/admin` |
| `components/AppLayout.jsx` | Shows **Admin panel** nav (and hides Dashboard/Events) for an admin |
| `pages/auth/Login.jsx`, `App.jsx` | Admins are routed to `/admin`; everyone else to `/dashboard` |

---

## 6. Key design decisions (for the interview)

- **Seeded, never self-signup** — the only way to become admin is the server-side
  seeder, so the role can't be claimed through the public API.
- **Idempotent seeder** — safe on every restart and in every environment.
- **One role authority + one route matcher** — `/api/admin/**` is gated in exactly
  one place; nothing admin-only leaks through a forgotten check.
- **Take down → DRAFT on restore** — a restored event goes back to the org as a
  draft rather than silently re-publishing moderated content.
- **Admin accounts are untouchable** — can't be deactivated, so you can't lock
  yourself (or the platform) out.
- **Reuses existing fields** — `role` and `active` were modelled from Phase 1, so
  this module is mostly wiring, not schema change.

---

## 7. How to verify

```bash
cd backend && ./mvnw test -Dtest=AdminFlowTest
# admin login (seeded) -> /me role ADMIN -> stats -> events list contains the event
# -> takedown -> restore -> find org -> deactivate -> org login 403 -> reactivate ->
# org login 200 -> deactivating an admin = 400; and a non-admin token = 403 everywhere
```

Manually: log in as `admin@eventplatform.local` / `Admin@12345` → you land on the
**Admin panel**. Take down a published event and reload its public link to see it's
gone; restore it. Deactivate an org and try logging in as that org (blocked);
reactivate it.
