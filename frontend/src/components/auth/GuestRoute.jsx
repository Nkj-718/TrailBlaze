
import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../../context/useAuth'

function GuestRoute() {
  const { isAuthenticated, loading } = useAuth()

  if (loading) {
    return <div className="auth-loading">Restoring your session...</div>
  }

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />
  }

  return <Outlet />
}

export default GuestRoute
