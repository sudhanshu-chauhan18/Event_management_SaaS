# Phase 11 — UI/UX polish (Module 11, cross-cutting)

**Module 11 of the brief.** Module 11 isn't a feature — it's the quality bar that
applies to *every* screen: clean, consistent, responsive, and pleasant to use.
Most of it was built in as the app grew (a shared UI kit, Tailwind, consistent
cards/badges/empty states, loading spinners, server-error surfacing). This phase
closes the remaining gaps.

---

## 1. What changed

### Route-based code-splitting
Every route component is now loaded with `React.lazy` + a `<Suspense>` fallback
(`PageLoader`). Result (measured at build):

| | Before | After |
|---|--------|-------|
| Main JS bundle | **859 KB** | **330 KB** |
| Recharts | in the main bundle | its own chunk, loaded only on the Dashboard / Participants pages |

The heavy charting library no longer costs anything on login, the public
registration page, or the event builder — it downloads on demand. The old
"chunk larger than 500 KB" warning is gone.

### Mobile navigation
The top nav was `hidden md:flex` — on a phone there was **no way to navigate**.
Added a hamburger toggle (`AppLayout`) that opens a menu panel with the same
links, auto-closing on route change. The app is now usable on small screens, not
just desktop.

### Scroll restoration
A `ScrollToTop` component resets scroll to the top on every route change, so
going from a long list to a detail page doesn't land you halfway down.

### Per-page document titles
A small `useDocumentTitle` hook sets the browser-tab title per page
(`Dashboard · EventPlatform`, `Admin panel · EventPlatform`, …). The **public
event page uses the event's own name**, so a shared link shows a meaningful tab
title and bookmark. The hook restores the previous title on unmount.

### Document metadata
`index.html` gained a `description` meta tag and a `theme-color` (the brand
indigo), alongside the existing `lang`, viewport and SVG favicon.

---

## 2. What was already in place (and stays the standard)

- **Shared UI kit** (`components/ui.jsx`): `Button` (variants + loading state),
  `Card`, `Badge`, `Alert`, `TextInput`, `Textarea`, `Select`, `Label`,
  `Spinner`, `PageLoader` — used everywhere for a consistent look.
- **Consistent patterns**: page headers, status badges with one color map
  (`STATUS_COLORS`), empty states, loading spinners, and server errors surfaced
  through `Alert` + the `errorMessage` helper.
- **Responsive grids** (`grid sm:grid-cols-2 lg:grid-cols-3`, tables in
  `overflow-x-auto`) on every list/dashboard.
- **Brandable public page**: the landing renderer already honors the organizer's
  chosen colors and fonts.

---

## 3. Files

| File | Change |
|------|--------|
| `App.jsx` | `React.lazy` for all routes + `<Suspense>` + `<ScrollToTop/>` |
| `components/ScrollToTop.jsx` | New — scroll reset on navigation |
| `components/AppLayout.jsx` | Mobile hamburger menu |
| `hooks/useDocumentTitle.js` | New — per-page tab titles |
| `pages/*` | `useDocumentTitle` applied to Dashboard, Events, Event detail, Participants, Admin, and the public page |
| `index.html` | `description` + `theme-color` meta |

No backend changes — this phase is frontend-only. The 15 backend integration
tests from earlier phases remain green.

---

## 4. Key design decisions (for the interview)

- **Lazy-load by route, not micro-optimize** — the clean win is keeping Recharts
  out of the initial bundle; splitting at the route boundary is simple and safe.
- **One `<Suspense>` boundary at the top** — every lazy page shares the same
  full-page loader, so there's no flash of empty layout.
- **Mobile nav closes on navigation** — a `useEffect` on `location.pathname`, so
  the menu never stays open over the new page.
- **Titles via a hook, not scattered effects** — one place to get the `· base`
  suffix and the cleanup right.

---

## 5. How to verify

```bash
cd frontend && npm run build
# Observe multiple chunks: a small index (~330 KB) and a separate Recharts chunk
# that only the Dashboard / Participants pages import.
```

Manually: shrink the browser to a phone width → the hamburger appears and the menu
works. Navigate between pages → the tab title updates and the page starts at the
top. Open a published event link → the tab shows the event's name.
