# Phase 3 — Event creation (Module 3)

**Module 3 of the brief.** Organizations create events with full details and media,
then view, edit and delete them. Everything is scoped to the owning organization.

> Build order note: the dashboard (Module 2) aggregates events *and* registrations,
> so it's built after the data modules exist. Event creation (this phase) is that
> first data module.

---

## 1. What a user can do

- Create an event with: name, description, category, date, start/end time,
  venue or online link, mode (online/offline), organizer details, contact info.
- Upload an **event banner** and **event logo** (bonus: promo video link field).
- See all their events in a grid with status badges.
- Open an event to view its details; edit or delete it.

---

## 2. Data model — `events`

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK | |
| organization_id | BIGINT FK → organizations | `fk_event_org`, indexed. The ownership link. |
| name | VARCHAR NOT NULL | |
| description | TEXT | |
| category | VARCHAR | |
| event_date | DATE | |
| start_time / end_time | TIME | |
| mode | VARCHAR NOT NULL | `OFFLINE` / `ONLINE` |
| venue | VARCHAR | offline location |
| online_url | VARCHAR | online link |
| organizer_name / organizer_email / organizer_phone | VARCHAR | |
| contact_email / contact_phone | VARCHAR | |
| banner_url / logo_url | VARCHAR | public `/uploads/...` paths |
| promo_video_url | VARCHAR | bonus |
| status | VARCHAR NOT NULL | `DRAFT` → (`PUBLISHED`/`CLOSED`/`CANCELLED`/`TAKEN_DOWN`), lifecycle used from Phase 7 |
| created_at / updated_at | TIMESTAMP | |

Fields added later: slug + publishedAt (Phase 7), registration window + capacity
(Phase 6).

---

## 3. API (all require a Bearer token)

| Method | Path | Body | Purpose |
|--------|------|------|---------|
| GET | `/api/events` | — | List this org's events (summaries) |
| POST | `/api/events` | JSON `EventRequest` | Create (starts as DRAFT) |
| GET | `/api/events/{id}` | — | Full detail (owner only) |
| PUT | `/api/events/{id}` | JSON `EventRequest` | Update |
| DELETE | `/api/events/{id}` | — | Delete (+ remove its media files) |
| POST | `/api/events/{id}/banner` | multipart `file` | Upload/replace banner |
| POST | `/api/events/{id}/logo` | multipart `file` | Upload/replace logo |

---

## 4. Server-side access control (the key idea, demonstrated)

The current organization comes from the **JWT principal**
(`@AuthenticationPrincipal OrgPrincipal`), never from the request body. Every
service method is scoped by that org id:

```java
eventRepository.findByIdAndOrganizationId(eventId, orgId)
        .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
```

So if org B requests org A's event id, the query returns nothing → **404**. We
return 404 (not 403) so existence isn't even leaked. This is proven by
`EventOwnershipTest`:

- owner reads/updates their event ✓
- other org gets **404** on read and update ✓
- other org's list is empty ✓
- unauthenticated list request → **401** ✓

---

## 5. Frontend

| File | Role |
|------|------|
| `src/api/events.js` | Event API wrappers + date/time/status helpers |
| `pages/events/EventsList.jsx` | Grid of events, status badges, empty & loading states, "Create event" |
| `pages/events/EventForm.jsx` | Create/edit form in sections (details, date & location, organizer, media). On save, creates/updates then uploads banner/logo. Venue/online field switches with mode. |
| `pages/events/EventDetail.jsx` | Event overview with header, details, and a tab bar (Landing / Form / Tickets / Participants fill in as those phases land). Edit & delete actions. |

---

## 6. How to verify

```bash
cd backend && ./mvnw test -Dtest=EventOwnershipTest   # 3 tests
```

Manually: log in → Events → Create event → fill the form + upload a banner →
save → you land on the event detail page; edit and delete both work.
