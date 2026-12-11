# Phase 9 — Event management & analytics (Modules 9 + 2)

**Modules 9 and 2 of the brief.** This phase turns the registration data from
Phase 8 into insight. The organizer gets:

- **Per-event management (Module 9):** a participant list with **search** (name /
  email / registration ID) and **ticket filter**, headline **stats**, a
  **registrations-over-time chart**, a **ticket breakdown**, a per-registration
  **detail view**, and **CSV export**.
- **Organization dashboard (Module 2):** totals across all events, a
  **registrations-by-event** chart, **upcoming events**, and a **recent
  registrations** feed.

No schema change — everything here is **read-only analytics** over existing tables.

---

## 1. What a user can do

**Dashboard (`/dashboard`):** see total events / published / drafts /
registrations at a glance, a bar chart of registrations per event, the next 5
upcoming events, and the latest sign-ups.

**Event → Participants tab (`/events/:id/participants`):**
- **Stats:** total registrations, capacity, seats remaining, ticket types.
- **Charts:** registrations over time (line) + per-ticket breakdown (bars).
- **Table:** every participant with name, email, phone, ticket, registration ID,
  status. **Search** as you type; **filter** by ticket. **View** opens the full
  submitted form for that registration.
- **Export CSV:** downloads all participants (one column per form field).

---

## 2. API (all authenticated, org-scoped)

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/dashboard` | Module 2 — org-wide counters, chart data, feeds |
| GET | `/api/events/{id}/registrations?q=&ticketId=` | Module 9 — participant list, searchable/filterable |
| GET | `/api/events/{id}/stats` | Module 9 — per-event stats for the charts |
| GET | `/api/events/{id}/registrations/export` | Module 9 — CSV download |

Every per-event endpoint runs `EventService.getOwned(orgId, eventId)` first, so
another org gets **404** (never leaking existence) — verified by the test.

### Payload shapes
- **`OrgDashboardResponse`** — `totalEvents`, `publishedEvents`, `draftEvents`,
  `closedEvents`, `totalRegistrations`, `upcomingEvents[]`,
  `registrationsByEvent[]` (`{eventId,eventName,count}`), `recentRegistrations[]`.
- **`EventStatsResponse`** — `totalRegistrations`, `maxRegistrations`,
  `seatsRemaining`, `ticketBreakdown[]` (`{ticketCategoryId,name,count,capacity}`,
  plus a "No ticket" bucket when applicable), `registrationsByDay[]`
  (`{date,count}`).
- **`ParticipantResponse`** — identity columns + `ticketName`, `status`,
  `createdAt`, and the full `answers` snapshot for the detail view.

---

## 3. How the aggregation works (`DashboardService`)

- **Search / filter** is one JPQL query with nullable params: `q` matches
  name/email/code case-insensitively, `ticketId` filters by category — either may
  be null for "no filter".
- **Registrations by event** uses a single `group by` query
  (`countsByEventForOrg`) rather than N per-event counts, then joins names in
  memory.
- **Registrations over time** groups registrations by **calendar day** in Java
  (via `Instant → LocalDate`) into a `TreeMap`, so it stays **database-agnostic**
  (no `DATE_TRUNC` that differs between H2 and MySQL).
- **Ticket breakdown** counts registrations per ticket id and lines them up
  against the event's ticket categories (so a 0-count ticket still shows).

### CSV export
Columns are **dynamic**: fixed `Registration ID, Ticket, Status, Registered At`
followed by **one column per form-field label** (discovered from the stored answer
snapshots, in first-seen order). Values are CSV-escaped (quotes doubled, fields
with commas/quotes/newlines wrapped), checkbox arrays joined with `; `, and the
file is written with a **UTF-8 BOM** so Excel opens non-ASCII correctly.

---

## 4. Frontend

| File | Role |
|------|------|
| `api/dashboard.js` | `org()`, `participants()`, `stats()`, `exportCsv()` (blob download so the JWT rides in the header) |
| `pages/Dashboard.jsx` | Module 2 dashboard — stat cards, Recharts bar chart, upcoming + recent feeds |
| `pages/events/EventParticipants.jsx` | Module 9 — stats, line + bar charts, searchable/filterable table, detail modal, CSV button |
| `pages/events/EventDetail.jsx` | "Participants" tab now links through |
| `App.jsx` | `/events/:id/participants` route |

Charts use **Recharts**. The participant table reloads on a **250 ms debounce**
as you type, and the ticket filter reloads immediately.

---

## 5. Key design decisions (for the interview)

- **Read-only, no new tables** — analytics are derived from registrations/events,
  so there's nothing to keep in sync.
- **Ownership on every call** — the same `getOwned` guard as the rest of the app;
  no dashboard endpoint can read another org's data.
- **Grouping in Java, not SQL date functions** — keeps the same code working on H2
  (dev/test) and MySQL (prod) without dialect-specific SQL.
- **CSV columns driven by the stored answer snapshot** — the export always matches
  whatever custom form the organizer built, with no hard-coded fields.
- **CSV fetched as a blob** — a plain `<a download>` can't send the JWT header, so
  the client downloads via axios and saves with an object URL.
- **Module 2 built now, not in Phase 2** — the org dashboard needs registration
  data to be meaningful, so it was deferred until that data existed.

---

## 6. How to verify

```bash
cd backend && ./mvnw test -Dtest=DashboardFlowTest
# org dashboard counts (1 event, 2 registrations) -> participant list (2) ->
# search q=asha (1) -> ticket filter (2) -> stats (totals + breakdown) ->
# CSV export contains the header + both participants -> cross-org = 404
```

Manually: register a couple of participants on a published event, open the event →
**Participants** tab → see the stats and charts, search by name, filter by ticket,
click **View** on a row to see the full form, then **Export CSV** and open it. The
**Dashboard** home shows the org-wide totals and the registrations-by-event chart.
