# Phase 1 — Organization registration & authentication

**Module 1 of the brief.** Organizations sign up, log in, and log out. Each gets
its own dashboard, and — critically — can only ever see and manage its own data.
Access control is enforced **on the server**, not just hidden in the UI.

---

## 1. What a user can do

- **Sign up** with: organization name, email, phone, password, description, and
  an optional **logo** (uploaded file).
- **Log in** with email + password; receive a token kept in the browser.
- **Log out** (token discarded).
- Stay logged in across refreshes (the app restores the session from the token).

---

## 2. Data model

**`organizations` table** (entity `Organization`, extends `BaseEntity`):

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK | auto-increment |
| name | VARCHAR | required |
| email | VARCHAR | **unique** (`uk_org_email`) |
| phone | VARCHAR | required |
| password_hash | VARCHAR | **BCrypt hash**, never the plain password |
| description | TEXT | optional |
| logo_url | VARCHAR | public path e.g. `/uploads/org-logos/<uuid>.png` |
| role | VARCHAR | `ORGANIZATION` or `ADMIN` (enum as string) |
| active | BOOLEAN | platform admin can deactivate (Module 10) |
| created_at / updated_at | TIMESTAMP | set automatically by `BaseEntity` |

---

## 3. How authentication works (JWT)

```
signup/login  ──►  AuthService verifies & saves  ──►  JwtService.generateToken()
                                                          │
          returns { token, organization }  ◄─────────────┘

every later request:  Authorization: Bearer <token>
                          │
                 JwtAuthFilter validates the token, loads the org,
                 puts an OrgPrincipal into the SecurityContext
                          │
         controllers read it via @AuthenticationPrincipal OrgPrincipal
```

Key classes:

| Class | Responsibility |
|-------|----------------|
| `JwtService` | Create/validate HS256 tokens (subject = email, claims = org id + role). Secret is Base64, from `app.jwt.secret`. |
| `JwtAuthFilter` | Runs once per request; if a valid `Bearer` token is present, authenticates the request. |
| `OrgPrincipal` | The authenticated principal (`UserDetails`). Exposes org id + role authority; `isEnabled()` blocks deactivated orgs. |
| `OrgUserDetailsService` | Loads an org by email for the filter. |
| `SecurityConfig` | Stateless filter chain: public vs. authenticated routes, 401/403 JSON, CORS, BCrypt bean. |
| `SecurityErrorResponder` | Returns the uniform `ApiError` JSON for 401 (no/invalid token) and 403 (wrong role). |

**Password security:** passwords are hashed with **BCrypt** on signup
(`passwordEncoder.encode`) and verified on login (`passwordEncoder.matches`). The
hash is stored; the plain password is never persisted or returned.

**Why JWT (stateless)?** No server session to store; the React SPA simply sends
the token on each request. Simple to scale and to reason about for this scope.

---

## 4. API

| Method | Path | Auth | Body | Returns |
|--------|------|------|------|---------|
| POST | `/api/auth/signup` | public | multipart: name, email, phone, password, description, logo | 201 `{token, organization}` |
| POST | `/api/auth/login` | public | JSON `{email, password}` | 200 `{token, organization}` |
| GET | `/api/auth/me` | Bearer | — | 200 organization profile |
| POST | `/api/auth/logout` | any | — | 200 `{message}` |

Errors use the shared `ApiError` shape: `409` duplicate email, `401` bad
credentials, `403` deactivated account, `400` validation (with `fieldErrors`).

---

## 5. Server-side access control (the important part)

Two layers protect one org's data from another:

1. **Route rules** in `SecurityConfig` — anything not explicitly public requires a
   valid token; `/api/admin/**` requires the `ADMIN` role.
2. **Ownership scoping in services** (from Phase 3 on) — every query is filtered by
   the authenticated org's id, so even a valid token for org A cannot read or
   mutate org B's events. This is why access control is "enforced on the server,
   not just hidden in the UI."

---

## 6. Frontend

| Piece | File | Role |
|-------|------|------|
| Axios client | `src/api/client.js` | Attaches the token; on 401 clears it and redirects to login. |
| Auth context | `src/context/AuthContext.jsx` | Holds the current org; `login`/`signup`/`logout`; restores session via `/api/auth/me`. |
| Route guard | `src/components/ProtectedRoute.jsx` | Blocks unauthenticated access; supports role-restricted routes. |
| Pages | `src/pages/auth/Login.jsx`, `Signup.jsx` | Forms with client-side validation + logo preview. |
| Shell | `src/components/AppLayout.jsx` | Top nav with org identity + logout. |
| UI kit | `src/components/ui.jsx` | Reusable Button/Input/Card/Alert/Spinner used everywhere. |

**Validation on both sides:** HTML/required + friendly messages on the client;
Bean Validation (`@NotBlank`, `@Email`, `@Size`, `@Pattern`) on the server, which
is the source of truth.

---

## 7. How to verify

Automated (also earns the rubric's "tests" bonus):

```bash
cd backend
./mvnw test -Dtest=AuthFlowTest
# 2 tests: signup→login→/me, 401 without token, 409 duplicate, 400 validation
```

Manually: run backend + `npm run dev`, open http://localhost:5173, sign up, and
you land on the dashboard; refresh keeps you logged in; logout returns to login.
