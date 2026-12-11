/**
 * Two-column shell for the Login / Signup screens.
 *
 * On large screens the left is a branded gradient panel that sells the product
 * (headline + feature bullets); the right holds the form. On small screens the
 * panel collapses and only a compact logo + form remain, so it stays clean on
 * mobile. This replaces the plain centered card so the entry point feels like a
 * real product rather than a generic form.
 */
const FEATURES = [
  { icon: '🗓️', title: 'Create events in minutes', text: 'Details, banner, schedule and venue — all in one place.' },
  { icon: '🎨', title: 'Custom landing & form', text: 'Build a public page and a registration form, no code.' },
  { icon: '🎟️', title: 'Free registrations + tickets', text: 'Share one link, collect sign-ups, issue QR tickets.' },
  { icon: '📊', title: 'Live dashboard', text: 'Track registrations and attendance as they come in.' },
]

export default function AuthShell({ title, subtitle, children, footer }) {
  return (
    <div className="min-h-full grid lg:grid-cols-2">
      {/* Brand panel (desktop only) */}
      <aside className="hidden lg:flex relative flex-col justify-between p-12 overflow-hidden brand-gradient text-white">
        {/* decorative glow */}
        <div className="pointer-events-none absolute -top-24 -right-24 w-96 h-96 rounded-full bg-white/10 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-32 -left-16 w-96 h-96 rounded-full bg-black/10 blur-3xl" />

        <div className="relative flex items-center gap-2.5 font-bold text-lg">
          <span className="inline-flex items-center justify-center w-9 h-9 rounded-xl bg-white/15 backdrop-blur font-extrabold">
            E
          </span>
          EventPlatform
        </div>

        <div className="relative">
          <h2 className="text-3xl font-extrabold leading-tight max-w-sm">
            Everything you need to run an event.
          </h2>
          <p className="mt-3 text-white/80 max-w-sm">
            From a blank page to a published registration link — manage the whole lifecycle in one platform.
          </p>

          <ul className="mt-8 space-y-4 max-w-sm">
            {FEATURES.map((f) => (
              <li key={f.title} className="flex gap-3">
                <span className="shrink-0 inline-flex items-center justify-center w-9 h-9 rounded-lg bg-white/15 text-lg">
                  {f.icon}
                </span>
                <div>
                  <p className="font-semibold">{f.title}</p>
                  <p className="text-sm text-white/75">{f.text}</p>
                </div>
              </li>
            ))}
          </ul>
        </div>

        <p className="relative text-sm text-white/60">Built with Spring Boot, MySQL &amp; React.</p>
      </aside>

      {/* Form column */}
      <main className="flex items-center justify-center px-4 py-12">
        <div className="w-full max-w-md">
          <div className="text-center mb-7">
            {/* Compact logo — mainly for mobile where the panel is hidden */}
            <div className="lg:hidden inline-flex items-center justify-center w-12 h-12 rounded-xl brand-gradient text-white text-xl font-extrabold mb-3 shadow-sm shadow-indigo-500/40">
              E
            </div>
            <h1 className="text-2xl font-bold text-slate-900">{title}</h1>
            <p className="text-slate-500 mt-1">{subtitle}</p>
          </div>

          {children}

          {footer && <p className="text-center text-sm text-slate-500 mt-6">{footer}</p>}
        </div>
      </main>
    </div>
  )
}
