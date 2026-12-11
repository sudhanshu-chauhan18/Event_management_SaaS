import { useEffect, useState } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

/**
 * Shell for the authenticated organization area: a top navigation bar with the
 * org identity + logout, a content container, and a collapsible menu on small
 * screens so navigation works on mobile.
 */
export default function AppLayout() {
  const { org, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [mobileOpen, setMobileOpen] = useState(false)
  const isAdmin = org?.role === 'ADMIN'
  const home = isAdmin ? '/admin' : '/dashboard'

  // Close the mobile menu whenever the route changes.
  useEffect(() => { setMobileOpen(false) }, [location.pathname])

  function handleLogout() {
    logout()
    navigate('/login')
  }

  const links = isAdmin
    ? [{ to: '/admin', label: 'Admin panel' }]
    : [{ to: '/dashboard', label: 'Dashboard' }, { to: '/events', label: 'Events' }]

  const navItem = ({ isActive }) =>
    `px-3.5 py-2 rounded-lg text-sm font-semibold transition ${
      isActive ? 'bg-indigo-50 text-indigo-700 ring-1 ring-indigo-100' : 'text-slate-600 hover:bg-slate-100'
    }`

  return (
    <div className="min-h-full">
      <header className="bg-white/80 backdrop-blur-md border-b border-slate-200/70 sticky top-0 z-30">
        <div className="max-w-7xl mx-auto px-4 sm:px-6">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center gap-6">
              {/* Hamburger (mobile only) */}
              <button
                type="button"
                onClick={() => setMobileOpen((v) => !v)}
                aria-label="Toggle navigation menu"
                aria-expanded={mobileOpen}
                className="md:hidden -ml-1 p-2 rounded-lg text-slate-600 hover:bg-slate-100"
              >
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  {mobileOpen
                    ? <path d="M6 6l12 12M18 6L6 18" strokeLinecap="round" />
                    : <path d="M4 7h16M4 12h16M4 17h16" strokeLinecap="round" />}
                </svg>
              </button>

              <NavLink to={home} className="flex items-center gap-2.5 font-bold text-slate-900">
                <span className="inline-flex items-center justify-center w-9 h-9 rounded-xl brand-gradient text-white shadow-sm shadow-indigo-500/40 font-extrabold">
                  E
                </span>
                <span className="hidden sm:inline text-[15px] tracking-tight">EventPlatform</span>
              </NavLink>

              <nav className="hidden md:flex items-center gap-1">
                {links.map((l) => (
                  <NavLink key={l.to} to={l.to} className={navItem}>{l.label}</NavLink>
                ))}
              </nav>
            </div>

            <div className="flex items-center gap-3">
              <div className="flex items-center gap-2">
                {org?.logoUrl ? (
                  <img
                    src={org.logoUrl}
                    alt="logo"
                    className="w-8 h-8 rounded-full object-cover border border-slate-200"
                  />
                ) : (
                  <div className="w-8 h-8 rounded-full bg-slate-200 flex items-center justify-center text-sm font-semibold text-slate-600">
                    {org?.name?.charAt(0)?.toUpperCase()}
                  </div>
                )}
                <span className="hidden sm:block text-sm font-medium text-slate-700 max-w-[140px] truncate">
                  {org?.name}
                </span>
              </div>
              <button
                onClick={handleLogout}
                className="text-sm font-medium text-slate-600 hover:text-red-600 transition"
              >
                Logout
              </button>
            </div>
          </div>
        </div>

        {/* Mobile menu panel */}
        {mobileOpen && (
          <nav className="md:hidden border-t border-slate-200 px-4 py-3 space-y-1">
            {links.map((l) => (
              <NavLink
                key={l.to}
                to={l.to}
                className={(state) => `block ${navItem(state)}`}
              >
                {l.label}
              </NavLink>
            ))}
          </nav>
        )}
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 py-8">
        <Outlet />
      </main>
    </div>
  )
}
