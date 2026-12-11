import { lazy, Suspense } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import AppLayout from './components/AppLayout'
import ScrollToTop from './components/ScrollToTop'
import { PageLoader } from './components/ui'

// Route components are code-split (React.lazy) so the initial bundle stays small
// and each area — including the heavy charting pages — loads on demand.
const Login = lazy(() => import('./pages/auth/Login'))
const Signup = lazy(() => import('./pages/auth/Signup'))
const Dashboard = lazy(() => import('./pages/Dashboard'))
const EventsList = lazy(() => import('./pages/events/EventsList'))
const EventForm = lazy(() => import('./pages/events/EventForm'))
const EventDetail = lazy(() => import('./pages/events/EventDetail'))
const LandingBuilder = lazy(() => import('./pages/events/LandingBuilder'))
const LandingPreview = lazy(() => import('./pages/events/LandingPreview'))
const FormBuilder = lazy(() => import('./pages/events/FormBuilder'))
const TicketsManager = lazy(() => import('./pages/events/TicketsManager'))
const EventParticipants = lazy(() => import('./pages/events/EventParticipants'))
const AdminPanel = lazy(() => import('./pages/admin/AdminPanel'))
const PublicEventPage = lazy(() => import('./pages/public/PublicEventPage'))
const NotFound = lazy(() => import('./pages/NotFound'))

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
        <ScrollToTop />
        <Suspense fallback={<PageLoader />}>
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
        </Suspense>
      </BrowserRouter>
    </AuthProvider>
  )
}
