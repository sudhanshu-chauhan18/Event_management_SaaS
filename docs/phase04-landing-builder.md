# Phase 4 — Landing page builder (Module 4, the most important)

**Module 4 of the brief** — weighted heavily. Organizations build the public page
for an event **without writing code**: choose a template, customize colors/fonts,
edit hero text, and add / edit / reorder / hide sections (About, Schedule,
Speakers, Sponsors, Venue, FAQs, Contact, plus Highlights & Gallery). They can
**preview** the page before publishing.

---

## 1. What a user can do

- Open an event → **Landing page** tab → the builder.
- A default page is created automatically with the 7 standard sections seeded,
  so there's always a working template to edit (**"at least one layout"**).
- Pick a **template**: Classic or Modern (**bonus: two templates**).
- Customize **primary / secondary / background / text colors** and **font**.
- Edit the **hero heading & subheading**.
- **Add** a section (9 types), **edit** its heading + structured content,
  **reorder** with ↑/↓ buttons, **hide/show**, or **delete** it.
- Upload images for speaker photos, sponsor logos and a gallery.
- **Preview** the exact public page before publishing.

---

## 2. Data model

Two tables, 1-to-1 and 1-to-many with the event:

```
landing_pages                         landing_sections
──────────────────────                ──────────────────────────
id            PK                       id              PK
event_id      FK→events UNIQUE         landing_page_id FK→landing_pages
template      CLASSIC|MODERN           section_type    ABOUT|SCHEDULE|SPEAKERS|…
primary_color                          title
secondary_color                        sort_order      (position)
background_color                       enabled         (show/hide)
text_color                             content         TEXT  (JSON)
font_family
hero_heading
hero_subheading
```

**Why JSON for `content`?** Each section type has a different shape (schedule
items, speakers, FAQs, …). Storing the structured body as JSON in one column
keeps the schema flexible and scalable without a separate table per section type
— a document-style column inside a relational schema. It's converted to/from a
Jackson `JsonNode` by `JsonNodeConverter` so the API still exchanges real JSON,
not an escaped string.

Section content shapes:
| Type | JSON |
|------|------|
| ABOUT | `{ body }` |
| HIGHLIGHTS | `{ items: [string] }` |
| SCHEDULE | `{ items: [{ time, title, description }] }` |
| SPEAKERS | `{ people: [{ name, role, photoUrl, bio }] }` |
| SPONSORS | `{ sponsors: [{ name, logoUrl, url }] }` |
| GALLERY | `{ images: [url] }` |
| VENUE | `{ address, mapUrl, note }` |
| FAQS | `{ faqs: [{ q, a }] }` |
| CONTACT | `{ email, phone, website, note }` |

---

## 3. API (nested under the event; owner only)

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/events/{id}/landing` | Get page; auto-creates a default one with seeded sections |
| PUT | `/api/events/{id}/landing/settings` | Save template/colors/font/hero |
| POST | `/api/events/{id}/landing/sections` | Add a section |
| PUT | `/api/events/{id}/landing/sections/{sectionId}` | Edit title/content/enabled |
| DELETE | `/api/events/{id}/landing/sections/{sectionId}` | Remove a section |
| PUT | `/api/events/{id}/landing/sections/reorder` | New order (list of section ids) |
| POST | `/api/events/{id}/landing/images` | Upload an image, returns its URL |

Ownership: every call runs `eventService.getOwned(orgId, eventId)` first, so a
landing page can only be touched by the org that owns the event (returns 404
otherwise). `reorder` validates that the id list covers every section exactly once.

---

## 4. Frontend

| File | Role |
|------|------|
| `src/api/landing.js` | API wrappers + section-type & font option lists |
| `components/landing/LandingRenderer.jsx` | Renders the full themed page (both templates, all 9 section types). **Reused** for Preview now and the public page in Phase 7/8 — "what you see is what visitors get". |
| `components/landing/SectionEditor.jsx` | Type-specific editors (text, list "repeaters", image upload) for one section |
| `pages/events/LandingBuilder.jsx` | The builder: appearance panel + section cards with ↑/↓, hide, delete, add |
| `pages/events/LandingPreview.jsx` | Full-page preview using `LandingRenderer` |

---

## 5. Key design decisions (for the interview)

- **Default-seed on first open** → organizers never face a blank page; they edit a
  ready template. Matches "at least one layout/template".
- **JSON section content + converter** → flexible section types without schema
  churn; the renderer and editor agree on the shape per type.
- **One renderer, two uses** → Preview and the (future) public page share
  `LandingRenderer`, guaranteeing the preview is faithful.
- **Reorder via a full id list** → simple, race-free: the server reassigns
  `sort_order` from the given order; up/down buttons just swap two ids (drag-drop
  can post the same payload later — bonus).

---

## 6. How to verify

```bash
cd backend && ./mvnw test -Dtest=LandingBuilderTest
# defaults (7 sections, CLASSIC) → settings (MODERN+color) → add section →
# reorder validation (wrong count = 400) → delete → cross-org 404
```

Manually: open an event → **Landing page** → change the template & colors, edit
the About/Schedule/Speakers sections, reorder them, then **Preview**.
