import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import AppLayout from './components/AppLayout'
import { PageLoader } from './components/ui'
import Login from './pages/auth/Login'
import Signup from './pages/auth/Signup'
import Dashboard from './pages/Dashboard'
import EventsList from './pages/events/EventsList'
import EventForm from './pages/events/EventForm'
import EventDetail from './pages/events/EventDetail'
import LandingBuilder from './pages/events/LandingBuilder'
import LandingPreview from './pages/events/LandingPreview'
import FormBuilder from './pages/events/FormBuilder'
import TicketsManager from './pages/events/TicketsManager'
import EventParticipants from './pages/events/EventParticipants'
import AdminPanel from './pages/admin/AdminPanel'
import PublicEventPage from './pages/public/PublicEventPage'
import NotFound from './pages/NotFound'

// Redirects already-logged-in users away from the login/signup pages.
function PublicOnly({ children }) {
  const { isAuthenticated, loading, org } = useAuth()
  if (loading) return <PageLoader />
  if (isAuthenticated) return <Navigate to={org?.role === 'ADMIN' ? '/admin' : '/dashboard'} replace />
  return children
}

// Sends authenticated users to their home (admins to the admin panel).
function HomeRedirect() {
  const { isAuthenticated, loading, org } = useAuth()
  if (loading) return <PageLoader />
  if (!isAuthenticated) return <Navigate to="/login" replace />
  return <Navigate to={org?.role === 'ADMIN' ? '/admin' : '/dashboard'} replace />
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<PublicOnly><Login /></PublicOnly>} />
          <Route path="/signup" element={<PublicOnly><Signup /></PublicOnly>} />

          {/* Anonymous public event page (no auth, no app shell) */}
          <Route path="/e/:slug" element={<PublicEventPage />} />

          {/* Authenticated organization area */}
          <Route element={<ProtectedRoute />}>
            <Route element={<AppLayout />}>
              <Route path="/dashboard" element={<Dashboard />} />
              <Route path="/events" element={<EventsList />} />
              <Route path="/events/new" element={<EventForm />} />
              <Route path="/events/:id" element={<EventDetail />} />
              <Route path="/events/:id/edit" element={<EventForm />} />
              <Route path="/events/:id/landing" element={<LandingBuilder />} />
              <Route path="/events/:id/landing/preview" element={<LandingPreview />} />
              <Route path="/events/:id/form" element={<FormBuilder />} />
              <Route path="/events/:id/tickets" element={<TicketsManager />} />
              <Route path="/events/:id/participants" element={<EventParticipants />} />

              {/* Admin-only area (Module 10) */}
              <Route element={<ProtectedRoute role="ADMIN" />}>
                <Route path="/admin" element={<AdminPanel />} />
              </Route>
            </Route>
          </Route>

          <Route path="/" element={<HomeRedirect />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
