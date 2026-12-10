# Phase 6 — Ticket categories & capacity (Module 6)

**Module 6 of the brief.** An event can offer several kinds of tickets — e.g.
**General**, **VIP**, **Early Bird** — each **free or paid** and each with an
optional **capacity limit**. The platform tracks how many have been issued so it
can show availability and mark a category **sold out**.

---

## 1. What a user can do

- Open an event → **Tickets** tab.
- On first open, one default **General Admission** (free, unlimited) is seeded, so
  every event has a working ticket out of the box.
- **Add** a ticket type with a name, description, **price** (0 = free) and
  **capacity** (blank = unlimited).
- **Edit**, **reorder** (↑/↓), **activate/deactivate**, and **delete** types.
- See per-type **sold / capacity / left** and a **Sold out** badge, plus the event's
  **total capacity** (sum of all finite categories).
- Active tickets show on the landing-page **Preview** above the registration form.

---

## 2. Data model

One table, many-to-one with the event:

```
ticket_categories
────────────────────────────────
id            PK
event_id      FK → events (fk_ticket_event)   [indexed]
name          VARCHAR NOT NULL        -- "General", "VIP", …
description   VARCHAR
price         DECIMAL(10,2) NOT NULL  -- 0 = free
capacity      INT                      -- null = unlimited
sold          INT NOT NULL             -- issued so far (incremented in Phase 8)
sort_order    INT NOT NULL
active        BOOLEAN NOT NULL         -- available for registration
created_at    TIMESTAMP
updated_at    TIMESTAMP
```

**Computed (not stored), returned in the API response:**
- `available` = `capacity − sold` (null when unlimited)
- `soldOut` = `capacity != null && sold >= capacity`
- `free` = `price == 0`

`sold` is the key to capacity enforcement: Phase 8 increments it inside the
registration transaction and refuses a registration when `soldOut`, so capacity is
enforced atomically on the server, not in the UI.

---

## 3. API (nested under the event; owner only)

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/events/{id}/tickets` | List categories; seeds a default on first access |
| POST | `/api/events/{id}/tickets` | Add a category |
| PUT | `/api/events/{id}/tickets/{ticketId}` | Edit a category |
| DELETE | `/api/events/{id}/tickets/{ticketId}` | Remove a category |
| PUT | `/api/events/{id}/tickets/reorder` | New order (list of ids) |

Ownership: every call runs `eventService.getOwned(orgId, eventId)` first → 404 for
another org's event.

**Server-side rules:**
- `price` ≥ 0, `capacity` ≥ 1 if set (bean validation) → 400 otherwise.
- **Update** can't set `capacity` below `sold` (can't un-sell issued tickets) → 400.
- **Delete** is refused when `sold > 0` — deactivate instead → 400. This protects
  registration integrity once Phase 8 is live.
- `reorder` must list every id exactly once → 400.

---

## 4. Frontend

| File | Role |
|------|------|
| `src/api/tickets.js` | API wrappers + `formatPrice` (₹ / "Free") |
| `components/ticket/TicketEditor.jsx` | Edits one category (name, description, price, capacity, active); "Free" toggle zeroes price |
| `pages/events/TicketsManager.jsx` | The manager: category list with sold/capacity/left, sold-out & inactive badges, ↑/↓, delete, total-capacity summary |
| `pages/events/LandingPreview.jsx` | Now shows active ticket options above the registration form |

---

## 5. Key design decisions (for the interview)

- **`sold` counter on the category** → availability and sold-out are derived from one
  number that Phase 8 bumps transactionally; no scanning registrations to count.
- **null capacity = unlimited** → one nullable column models both limited and
  open-ended ticketing without a separate flag.
- **Guard rails over silent fixes** → can't shrink capacity below issued, can't
  delete a category with issued tickets (deactivate instead) — the data stays
  consistent with real registrations.
- **Price as `DECIMAL(10,2)`** → money is never stored as a float; 0 means free.

---

## 6. How to verify

```bash
cd backend && ./mvnw test -Dtest=TicketCategoryTest
# seeds default (free, unlimited) → add paid VIP w/ capacity (available computed) →
# negative price = 400 → capacity 0 = 400 → update capacity → delete → cross-org 404
```

Manually: open an event → **Tickets** → add a paid "VIP" with capacity 50 and a free
"Student" ticket, reorder them, then open the landing **Preview** to see both listed
above the form with price and "N left".
