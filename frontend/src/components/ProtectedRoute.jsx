import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { PageLoader } from './ui'

/**
 * Guards authenticated routes. While the session is being restored we show a
 * loader; if there's no authenticated org we redirect to /login. An optional
 * `role` prop restricts a route to a specific role (used for the admin panel).
 */
export default function ProtectedRoute({ role }) {
  const { isAuthenticated, loading, org } = useAuth()

  if (loading) return <PageLoader />
  if (!isAuthenticated) return <Navigate to="/login" replace />
  if (role && org?.role !== role) return <Navigate to="/dashboard" replace />

  return <Outlet />
}
