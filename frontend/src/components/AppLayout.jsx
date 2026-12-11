import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

/**
 * Shell for the authenticated organization area: a top navigation bar with the
 * org identity + logout, and a content container that renders the active route.
 */
export default function AppLayout() {
  const { org, logout } = useAuth()
  const navigate = useNavigate()
  const isAdmin = org?.role === 'ADMIN'
  const home = isAdmin ? '/admin' : '/dashboard'

  function handleLogout() {
    logout()
    navigate('/login')
  }

  const navItem = ({ isActive }) =>
    `px-3 py-2 rounded-lg text-sm font-medium transition ${
      isActive ? 'bg-indigo-50 text-indigo-700' : 'text-slate-600 hover:bg-slate-100'
    }`

  return (
    <div className="min-h-full">
      <header className="bg-white border-b border-slate-200 sticky top-0 z-30">
        <div className="max-w-7xl mx-auto px-4 sm:px-6">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center gap-6">
              <NavLink to={home} className="flex items-center gap-2 font-bold text-slate-900">
                <span className="inline-flex items-center justify-center w-8 h-8 rounded-lg bg-indigo-600 text-white">
                  E
                </span>
                <span className="hidden sm:inline">EventPlatform</span>
              </NavLink>
              <nav className="hidden md:flex items-center gap-1">
                {isAdmin ? (
                  <NavLink to="/admin" className={navItem}>
                    Admin panel
                  </NavLink>
                ) : (
                  <>
                    <NavLink to="/dashboard" className={navItem}>
                      Dashboard
                    </NavLink>
                    <NavLink to="/events" className={navItem}>
                      Events
                    </NavLink>
                  </>
                )}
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
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 py-8">
        <Outlet />
      </main>
    </div>
  )
}
