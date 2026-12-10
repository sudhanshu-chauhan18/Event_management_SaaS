# Phase 7 — Publishing & public link (Module 7)

**Module 7 of the brief.** An organizer **publishes** an event to make it live,
which produces a **shareable public URL**. Anyone with the link — no login — sees
the landing page, ticket options and registration form. **Unpublishing** takes it
offline again. Draft events are never reachable publicly.

---

## 1. What a user can do

- Open an event → **Overview** → **Publishing** card.
- **Publish** → the event gets an unguessable public slug and goes live; the card
  shows the **public URL** with **Copy link** and **Open ↗**.
- **Unpublish** → the link stops working (404) while the slug is retained, so
  re-publishing restores the *same* link.
- Share `…/e/{slug}` with anyone; they view the page and (Phase 8) register —
  without an account.

---

## 2. Data model (additions to `events`)

```
events  (new columns)
─────────────────────────────
public_slug   VARCHAR  UNIQUE   -- shareable id, set on first publish (null before)
published_at  TIMESTAMP          -- first publish time (null if never published)
status        ... (existing)     -- DRAFT ⇄ PUBLISHED drives public visibility
```

The **slug** is derived from the event name (`tech-fest-2026-a1b2c3`) plus a random
base-36 suffix, retried until unique. It's unguessable, so the link is effectively
private until shared — and stable across unpublish/republish.

---

## 3. API

**Owner (authenticated):**
| Method | Path | Purpose |
|--------|------|---------|
| POST | `/api/events/{id}/publish` | Assign slug (first time), set status PUBLISHED + publishedAt |
| POST | `/api/events/{id}/unpublish` | Set status DRAFT (slug kept) |

Both run `getOwned(orgId, eventId)` → 404 for another org's event.

**Public (anonymous — `/api/public/**`, no auth):**
| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/public/events/{slug}` | The published page payload; 404 unless PUBLISHED |

The public response is assembled by `PublicEventService` and deliberately excludes
owner-only data (org id, status, audit timestamps). It bundles everything the page
needs in one request:

```
PublicEventResponse
├── slug
├── event        (public-safe subset: name, description, date/time, mode, venue,
│                 online URL, organizer name, contact, banner/logo/promo video)
├── landing      (LandingPageResponse — ENABLED sections only)
├── tickets      (active ticket categories, with computed price/availability)
└── formFields   (the registration form, in order)
```

Visibility rules enforced server-side: **only PUBLISHED** events resolve; **hidden
landing sections** and **inactive tickets** are filtered out of the public payload.

---

## 4. Frontend

| File | Role |
|------|------|
| `src/api/events.js` | `publish()` / `unpublish()` wrappers |
| `src/api/public.js` | `publicApi.getEvent(slug)` + `publicUrl(slug)` (uses `window.location.origin`) |
| `pages/public/PublicEventPage.jsx` | The anonymous page at `/e/:slug`; **reuses `LandingRenderer` + `FormRenderer`**, shows ticket options; 404 view for unpublished/bad links |
| `pages/events/EventDetail.jsx` | Publishing card: publish/unpublish, live badge, copyable public URL, open-in-new-tab |
| `App.jsx` | `/e/:slug` route mounted **outside** `ProtectedRoute`/`AppLayout` (no login, no app chrome) |

The public page shares the exact renderers the builder/preview use, so what the
organizer designed is what the public sees.

---

## 5. Key design decisions (for the interview)

- **Slug, not numeric id, in the public URL** → ids aren't enumerable; the link is
  private-by-obscurity until shared, and there's no cross-event guessing.
- **Status gates visibility, slug is permanent** → unpublish/republish toggles
  access without breaking a link that's already been shared.
- **One assembled public payload** → the page loads in a single request, and the
  server decides exactly what's public (no over-fetching, no owner data leak).
- **Reuse the renderers** → `LandingRenderer`/`FormRenderer` serve builder preview
  *and* the live page — one code path, guaranteed parity.
- **Registration persistence deferred to Phase 8** → the public form renders and
  validates now; the public submit endpoint (writing registrations, decrementing
  ticket capacity) is Module 8.

---

## 6. How to verify

```bash
cd backend && ./mvnw test -Dtest=PublishFlowTest
# guess slug = 404 → publish (slug + PUBLISHED + publishedAt) → public GET 200 with
# event/landing/tickets/formFields and NO owner-only fields → unpublish → slug 404 →
# cross-org publish = 404
```

Manually: open an event → **Publish event** → **Copy link** → open it in a private/
incognito window (logged out) and confirm the landing page, tickets and form render;
then **Unpublish** and reload the link to see the "not available" page.
