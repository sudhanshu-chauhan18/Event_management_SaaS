# Phase 5 — Dynamic registration form builder (Module 5)

**Module 5 of the brief.** Each event can collect different information, so
organizers build the **registration form** themselves — no fixed schema. They add
and remove fields, mark each required or optional, choose a field type, add options
for choice fields, and set basic validation rules. The form then appears
automatically on the event's public landing page.

---

## 1. What a user can do

- Open an event → **Registration form** tab → the builder.
- On first open, three sensible **default fields** are seeded — Full Name, Email,
  Phone — so there's always a usable starting form to edit.
- **Add** a field, **edit** it, **remove** it, and **reorder** with ↑/↓.
- Mark each field **required or optional**.
- Choose a **field type**: short text, long text, email, phone, number, dropdown,
  radio, checkbox, date, and **file upload (bonus)**.
- For **dropdown / radio / checkbox**, add custom **options** (one per line).
- Set **basic validation**: required fields, plus email and phone format (intrinsic
  to those types). **Bonus custom rules**: min/max length for text, min/max value
  for numbers.
- See a **live preview** of the exact form participants will fill, both in the
  builder (side panel) and on the landing-page **Preview** (injected into the page).

---

## 2. Data model

One table, many-to-one with the event:

```
form_fields
────────────────────────────────
id           PK
event_id     FK→events
label        (e.g. "College name")
field_type   SHORT_TEXT|LONG_TEXT|EMAIL|PHONE|NUMBER|
             DROPDOWN|RADIO|CHECKBOX|DATE|FILE
required     boolean
sort_order   (position)
placeholder
help_text
options      TEXT (JSON array of strings — choice types only)
min_length   nullable  ┐ bonus custom rules
max_length   nullable  │ (text length limits)
min_value    nullable  │ (number range)
max_value    nullable  ┘
```

**Why one flexible table?** Every field, regardless of type, shares the same
attributes (label, required, order, help). The type-specific parts are just the
`options` array (for choice types) and the numeric/length rule columns, which are
nullable and ignored for types that don't use them. `options` is stored as JSON via
the same `JsonNodeConverter` used for landing sections, so the API exchanges a real
JSON array rather than an escaped string. Field **answers** (what participants
submit) are a separate concern handled in Phase 8.

---

## 3. API (nested under the event; owner only)

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/events/{id}/form-fields` | List fields; seeds 3 defaults on first access |
| POST | `/api/events/{id}/form-fields` | Add a field |
| PUT | `/api/events/{id}/form-fields/{fieldId}` | Edit a field |
| DELETE | `/api/events/{id}/form-fields/{fieldId}` | Remove a field |
| PUT | `/api/events/{id}/form-fields/reorder` | New order (list of field ids) |

Ownership: every call runs `eventService.getOwned(orgId, eventId)` first, so a
form can only be touched by the org that owns the event (404 otherwise).

**Server-side validation of the field definition** (`FormFieldService.validate`):
- Choice types (dropdown/radio/checkbox) must have **at least one option** → 400.
- `minLength`/`maxLength` and `minValue`/`maxValue` must not be inverted → 400.
- `label` and `fieldType` are required (bean validation on the request).
- `reorder` must list every field id exactly once → 400.

Options are cleared automatically when a field's type is changed to one that
doesn't use them, so stale data can't linger.

---

## 4. Validation: two layers

| Layer | What it checks | Where |
|-------|----------------|-------|
| **Field definition** | A valid form *design* (choice fields have options, sane rule ranges) | `FormFieldService` (server) |
| **Participant answer** | A valid *submission* (required filled, email/phone format, length/range) | `FormRenderer` now (client); re-checked server-side on submit in Phase 8 |

`FormRenderer` already enforces: required fields, email regex, phone format,
text min/max length, and number min/max range — the same rules Phase 8 will
re-validate on the server (never trust the client).

---

## 5. Frontend

| File | Role |
|------|------|
| `src/api/formFields.js` | API wrappers + `FIELD_TYPES` metadata (labels, `hasOptions`, `numeric`) |
| `components/form/FieldEditor.jsx` | Edits one field; shows only the inputs relevant to the chosen type (options / length / range) |
| `components/form/FormRenderer.jsx` | Renders the live, validating form from field definitions. **Reused**: builder preview now, public registration page in Phase 8 |
| `pages/events/FormBuilder.jsx` | The builder: field list (↑/↓, delete, inline edit) + add-field editor + live preview panel |
| `pages/events/LandingPreview.jsx` | Now injects `FormRenderer` into the landing page's registration slot — "the form appears automatically on the public page" |

`FormRenderer` with no `onSubmit` is a non-submitting preview; Phase 8 passes an
`onSubmit` that posts answers to the public registration endpoint.

---

## 6. Key design decisions (for the interview)

- **One renderer, two uses** → the builder preview and the public form share
  `FormRenderer`, so what the organizer previews is exactly what participants get.
- **Seed sensible defaults** → organizers start from Name/Email/Phone instead of a
  blank form, but can remove or change any of them.
- **Nullable rule columns, not a rules blob** → min/max length and value are plain
  nullable columns: easy to validate, query and show, and they map cleanly to the
  bonus "custom rules" requirement.
- **Definition vs. answer validation separated** → the builder validates the form's
  *design*; participant *answers* are validated by the renderer now and re-checked
  on the server in Phase 8.

---

## 7. How to verify

```bash
cd backend && ./mvnw test -Dtest=FormBuilderTest
# seeds 3 defaults → add DROPDOWN with options → choice field w/o options = 400 →
# reorder validation (wrong count = 400) → valid reorder → delete → cross-org 404
```

Manually: open an event → **Registration form** → add a "College" short-text field
and a "T-Shirt Size" dropdown with options, mark some required, reorder them, watch
the live preview; then open the landing **Preview** and see the form on the page.
