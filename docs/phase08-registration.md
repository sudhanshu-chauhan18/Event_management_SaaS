# Phase 8 — Registration & confirmation (Module 8)

**Module 8 of the brief.** A visitor on the public event page **fills the
registration form, picks a ticket, and submits — with no account**. The server
validates the answers, enforces the registration window and capacity, claims a
seat atomically, saves the registration with a **unique registration ID**, sends
a **confirmation email**, and returns a **confirmation page** with a **QR ticket**
(the bonus). This phase also adds the registration-gating controls from Module 6/7:
a **registration window** (start/end dates), a **max-registrations cap**, and the
organizer **Close / Reopen registrations** action.

---

## 1. What a user can do

**Visitor (anonymous, on `…/e/{slug}`):**
- Choose a ticket category (when the event has active ones) — sold-out categories
  are disabled.
- Fill the registration form (same fields, same validation as the builder preview).
- Submit → see a **confirmation screen**: unique **Registration ID**, event/ticket
  summary, and a **QR ticket** that can be **downloaded**.
- Receive a **confirmation email** (console fallback in dev; see §6).
- If registration is **closed, full, or outside its date window**, the page shows
  the reason instead of the form.

**Organizer:**
- Set a **registration window** (opens / closes dates) and a **max-registrations**
  cap when creating/editing the event.
- From **Overview → Publishing → Registrations**: **Close registrations** (page
  stays viewable, new sign-ups rejected) and **Reopen registrations** later.

---

## 2. Data model

### New table `registrations`

```
registrations
──────────────────────────────────────────────
id                 BIGINT  PK
event_id           BIGINT  FK → events        (idx_reg_event)
ticket_category_id BIGINT  FK → ticket_categories  (nullable — events can have no tickets)
registration_code  VARCHAR UNIQUE               (idx_reg_code) -- "REG-XXXXXXXX"
participant_name   VARCHAR                      -- extracted from answers for search (Module 9)
participant_email  VARCHAR
participant_phone  VARCHAR
answers            TEXT (JSON)                  -- snapshot: [{fieldId,label,type,value}]
status             VARCHAR                      -- CONFIRMED (default) | CANCELLED
created_at/updated_at TIMESTAMP
```

### New columns on `events` (Module 6 gating)

```
events  (new columns)
──────────────────────────────
registration_start  DATE     -- registration opens (null = open from the start)
registration_end    DATE     -- registration closes (null = open until event)
max_registrations   INT      -- hard cap across the whole event (null = uncapped)
```

**Why store the answers as a JSON snapshot *with labels*?** If the organizer later
edits or deletes a form field, historical registrations stay intact and readable —
each answer carries the label/type it had at submit time. Name/email/phone are
*also* copied into real columns so Module 9 can search and export without parsing
JSON.

---

## 3. The registration flow (server-side)

`RegistrationService.register(slug, request)` — one `@Transactional` method:

1. **Resolve event by slug.** `CLOSED` → 400 "Registration is closed"; any non-
   `PUBLISHED` (DRAFT/CANCELLED/TAKEN_DOWN) → 404 (never leak existence).
2. **Window check.** Before `registrationStart` → 400 "hasn't opened yet"; after
   `registrationEnd` → 400 "has closed".
3. **Capacity check.** If `maxRegistrations` set and reached → 400 "event is full".
4. **Ticket selection.** If the event has active tickets, one is **required**; the
   id must belong to this event and be active.
5. **Validate + build answers.** Server re-runs the *same* rules as the client
   (required, email/phone format, number range, text length) — the client is never
   trusted. Builds the JSON snapshot and extracts name/email/phone.
6. **Claim a seat atomically** (when a ticket is chosen):

   ```sql
   UPDATE ticket_categories
      SET sold = sold + 1
    WHERE id = :id AND (capacity IS NULL OR sold < capacity)
   ```

   The conditional `UPDATE` returns the rows changed. **0 → the ticket is sold out**
   (lost the race) → 400. This makes oversell impossible even under concurrent
   submits, without locking.
7. **Save** with a unique `REG-XXXXXXXX` code (retried on the rare collision).
8. **Send confirmation email** — *best-effort*, wrapped so a mail failure never
   rolls back a valid registration.
9. Return the **confirmation** (code, event/ticket names, participant, QR URL).

---

## 4. API

**Public (anonymous — `/api/public/**`):**
| Method | Path | Purpose |
|--------|------|---------|
| POST | `/api/public/events/{slug}/register` | Submit a registration → confirmation JSON |
| GET | `/api/public/registrations/{code}` | Fetch a confirmation (reload-safe) |
| GET | `/api/public/registrations/{code}/qr` | PNG QR image for the ticket |

The public event payload (`GET /api/public/events/{slug}`) gained
`registrationOpen` (bool), `registrationMessage` (why it's closed, or null), and
`seatsRemaining` (null = uncapped) so the page can gate itself. It now also serves
**CLOSED** events (viewable, registration rejected) — not only PUBLISHED.

**Owner (authenticated):**
| Method | Path | Purpose |
|--------|------|---------|
| POST | `/api/events/{id}/close` | status → CLOSED (stops registration, page stays live) |
| POST | `/api/events/{id}/reopen` | status → PUBLISHED (assigns a slug if missing) |

`EventRequest` accepts `registrationStart`, `registrationEnd`,
`maxRegistrations` (`@Min(1)`); `EventResponse` echoes them.

---

## 5. Frontend

| File | Role |
|------|------|
| `components/form/FormRenderer.jsx` | Made reusable: `beforeFields` (ticket selector slot), `onSubmit` (throws surface inline as `formError`), `suppressDoneScreen`, `disabled` |
| `pages/public/PublicEventPage.jsx` | Ticket radio selection, posts via `publicApi.register`, **confirmation screen** with QR `<img>` + download link, closed/full notice from `registrationMessage` |
| `api/public.js` | `register(slug,payload)`, `getConfirmation(code)`, `qrUrl(code)` |
| `pages/events/EventForm.jsx` | "Registration window & capacity" card (start, end, max) |
| `pages/events/EventDetail.jsx` | **Registrations** row in the Publishing card: Close/Reopen + window/cap summary |
| `api/events.js` | `closeRegistrations()` / `reopenRegistrations()` |

The confirmation QR is served same-origin (via the Vite proxy in dev), so the
`download` attribute saves `ticket-REG-XXXX.png` directly.

---

## 6. Email & QR

- **QR** — ZXing encodes the registration code into a PNG (`QrCodeService`). The
  image is generated on demand at the `/qr` endpoint; nothing binary is stored.
- **Email** — `EmailService` uses an optional `JavaMailSender`. With
  `app.mail.enabled=false` (the default) or no SMTP configured, it **logs the
  message to the console** instead of failing. Point `app.mail.*` at Mailtrap (or
  any SMTP sandbox) to send for real. Either way, the send is best-effort and
  never breaks the registration transaction.

---

## 7. Key design decisions (for the interview)

- **Atomic conditional `UPDATE` for capacity** → no oversell under concurrency, no
  row locks, no read-then-write race.
- **Server re-validates everything** → the client rules are a convenience; the
  server is the source of truth and rejects anything invalid.
- **Answers as a labelled JSON snapshot** → historical records survive form edits;
  identity fields mirrored into columns for search/export.
- **Email failures are swallowed** → a flaky mail server must never cost a user
  their valid registration.
- **CLOSED ≠ unpublished** → a closed event stays viewable (people can still see
  details) but rejects new sign-ups; unpublish takes the page offline entirely.
- **Confirmation is re-fetchable by code** → reloading the confirmation URL works;
  the QR is stateless and regenerable.

---

## 8. How to verify

```bash
cd backend && ./mvnw test -Dtest=RegistrationFlowTest
# happy path (200 + code + QR) → confirmation GET → missing-required 400 →
# invalid-email 400 → VIP capacity-1 sold-out 400 → close → registrationOpen=false
# + register 400
```

Manually: publish an event with a ticket (capacity 1) → open `…/e/{slug}` logged
out → register → see the confirmation + QR, download it → try to register a second
time for the same 1-seat ticket (sold out) → back in the app, **Close
registrations** → reload the public page and confirm the form is replaced by the
closed notice.
