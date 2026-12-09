import { formatDate, formatTime } from '../../api/events'

/**
 * Renders a full event landing page from the builder data. Pure presentational —
 * used both for the in-app Preview and (later) the public page. Honors the chosen
 * template, theme colors and font. `children` lets callers inject the registration
 * form into the hero CTA slot.
 */
export default function LandingRenderer({ landing, event, children }) {
  if (!landing || !event) return null
  const theme = {
    primary: landing.primaryColor || '#4f46e5',
    secondary: landing.secondaryColor || '#06b6d4',
    bg: landing.backgroundColor || '#ffffff',
    text: landing.textColor || '#0f172a',
    font: landing.fontFamily || 'Inter',
  }
  const modern = landing.template === 'MODERN'
  const sections = (landing.sections || []).filter((s) => s.enabled)

  return (
    <div style={{ backgroundColor: theme.bg, color: theme.text, fontFamily: theme.font }}>
      {/* HERO */}
      <header className="relative">
        {event.bannerUrl && (
          <img src={event.bannerUrl} alt="" className="w-full h-64 sm:h-80 object-cover" />
        )}
        <div
          className={event.bannerUrl ? 'absolute inset-0 flex items-center' : 'py-16'}
          style={event.bannerUrl ? { background: 'linear-gradient(90deg, rgba(0,0,0,0.6), rgba(0,0,0,0.2))' } : {}}
        >
          <div className={`max-w-5xl mx-auto px-6 w-full ${modern ? 'text-left' : 'text-center'}`}>
            {event.logoUrl && (
              <img src={event.logoUrl} alt="" className={`w-16 h-16 rounded-xl object-cover border-2 border-white mb-4 ${modern ? '' : 'mx-auto'}`} />
            )}
            <h1 className={`font-extrabold ${modern ? 'text-4xl sm:text-5xl' : 'text-3xl sm:text-5xl'}`}
                style={{ color: event.bannerUrl ? '#fff' : theme.text }}>
              {landing.heroHeading || event.name}
            </h1>
            {landing.heroSubheading && (
              <p className="mt-3 text-lg" style={{ color: event.bannerUrl ? '#e5e7eb' : theme.text }}>
                {landing.heroSubheading}
              </p>
            )}
            <div className={`mt-4 flex flex-wrap gap-3 text-sm ${modern ? '' : 'justify-center'}`}
                 style={{ color: event.bannerUrl ? '#e5e7eb' : theme.text }}>
              <span>📅 {formatDate(event.eventDate)}{event.startTime && ` · ${formatTime(event.startTime)}`}</span>
              <span>{event.mode === 'ONLINE' ? '💻 Online' : `📍 ${event.venue || 'Venue TBD'}`}</span>
            </div>
          </div>
        </div>
      </header>

      {/* Registration CTA slot (form injected by the public page) */}
      {children && (
        <div className="max-w-5xl mx-auto px-6 -mt-8 relative z-10">{children}</div>
      )}

      {/* SECTIONS */}
      <main className="max-w-5xl mx-auto px-6 py-12 space-y-14">
        {sections.map((s) => (
          <Section key={s.id} section={s} theme={theme} event={event} modern={modern} />
        ))}
      </main>

      <footer className="border-t py-8 text-center text-sm" style={{ borderColor: '#e5e7eb' }}>
        <p>{event.name}</p>
        {event.contactEmail && <p className="mt-1 opacity-70">{event.contactEmail}</p>}
      </footer>
    </div>
  )
}

function SectionShell({ title, theme, modern, children }) {
  return (
    <section>
      {title && (
        <h2 className="text-2xl font-bold mb-5" style={{ color: modern ? theme.primary : theme.text }}>
          <span style={{ borderBottom: `3px solid ${theme.primary}` }} className="pb-1">{title}</span>
        </h2>
      )}
      {children}
    </section>
  )
}

function Section({ section, theme, event, modern }) {
  const c = section.content || {}
  const title = section.title

  switch (section.sectionType) {
    case 'ABOUT':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <p className="whitespace-pre-wrap leading-relaxed opacity-90">
            {c.body || event.description || 'No description yet.'}
          </p>
        </SectionShell>
      )

    case 'HIGHLIGHTS':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <ul className="grid sm:grid-cols-2 gap-3">
            {(c.items || []).map((item, i) => (
              <li key={i} className="flex items-start gap-2">
                <span style={{ color: theme.primary }}>✓</span>
                <span>{item}</span>
              </li>
            ))}
          </ul>
        </SectionShell>
      )

    case 'SCHEDULE':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <div className="space-y-4">
            {(c.items || []).map((it, i) => (
              <div key={i} className="flex gap-4">
                <div className="w-24 shrink-0 font-semibold" style={{ color: theme.primary }}>{it.time}</div>
                <div>
                  <p className="font-medium">{it.title}</p>
                  {it.description && <p className="text-sm opacity-70">{it.description}</p>}
                </div>
              </div>
            ))}
          </div>
        </SectionShell>
      )

    case 'SPEAKERS':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-6">
            {(c.people || []).map((p, i) => (
              <div key={i} className="text-center">
                {p.photoUrl ? (
                  <img src={p.photoUrl} alt="" className="w-24 h-24 rounded-full object-cover mx-auto" />
                ) : (
                  <div className="w-24 h-24 rounded-full mx-auto flex items-center justify-center text-2xl"
                       style={{ backgroundColor: theme.secondary + '33' }}>👤</div>
                )}
                <p className="mt-2 font-semibold">{p.name}</p>
                {p.role && <p className="text-sm opacity-70">{p.role}</p>}
                {p.bio && <p className="text-xs opacity-60 mt-1">{p.bio}</p>}
              </div>
            ))}
          </div>
        </SectionShell>
      )

    case 'SPONSORS':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <div className="flex flex-wrap items-center gap-8 justify-center">
            {(c.sponsors || []).map((sp, i) => (
              <a key={i} href={sp.url || '#'} target="_blank" rel="noreferrer" className="block">
                {sp.logoUrl ? (
                  <img src={sp.logoUrl} alt={sp.name} className="h-14 object-contain" />
                ) : (
                  <span className="font-semibold">{sp.name}</span>
                )}
              </a>
            ))}
          </div>
        </SectionShell>
      )

    case 'GALLERY':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
            {(c.images || []).map((src, i) => (
              <img key={i} src={src} alt="" className="w-full h-40 object-cover rounded-lg" />
            ))}
          </div>
        </SectionShell>
      )

    case 'VENUE':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <p className="font-medium">{c.address || event.venue}</p>
          {c.note && <p className="opacity-70 mt-1">{c.note}</p>}
          {c.mapUrl && (
            <a href={c.mapUrl} target="_blank" rel="noreferrer"
               className="inline-block mt-3 text-sm font-medium" style={{ color: theme.primary }}>
              View on map →
            </a>
          )}
        </SectionShell>
      )

    case 'FAQS':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <div className="space-y-4">
            {(c.faqs || []).map((f, i) => (
              <div key={i}>
                <p className="font-medium">{f.q}</p>
                <p className="opacity-70 text-sm mt-1">{f.a}</p>
              </div>
            ))}
          </div>
        </SectionShell>
      )

    case 'CONTACT':
      return (
        <SectionShell title={title} theme={theme} modern={modern}>
          <div className="space-y-1">
            {(c.email || event.contactEmail) && <p>✉️ {c.email || event.contactEmail}</p>}
            {(c.phone || event.contactPhone) && <p>📞 {c.phone || event.contactPhone}</p>}
            {c.website && <p>🌐 <a href={c.website} target="_blank" rel="noreferrer" style={{ color: theme.primary }}>{c.website}</a></p>}
            {c.note && <p className="opacity-70">{c.note}</p>}
          </div>
        </SectionShell>
      )

    default:
      return null
  }
}
