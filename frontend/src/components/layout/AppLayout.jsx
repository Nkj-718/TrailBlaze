
import { useState } from 'react'
import { Link, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { Bell, ChevronDown, LogOut, UserRound } from 'lucide-react'
import Sidebar from './Sidebar'
import { useAuth } from '../../context/useAuth'

const pageTitles = {
  '/profile': 'Profile',
  '/dashboard': 'Dashboard',
  '/roadmap': 'My Roadmap',
  '/mentor': 'AI Career Mentor',
  '/mentor/market-insights': 'Career Market Insights',
  '/resume': 'Resume',
  '/resume/review': 'Resume Review',
  '/resources': 'Resources',
  '/preparation/mock-tests': 'Mock Tests',
  '/preparation/interview': 'AI Interview',
  '/settings': 'Settings',
}

function AppLayout() {
  const [collapsed, setCollapsed] = useState(false)
  const [menuOpen, setMenuOpen] = useState(false)

  const location = useLocation()
  const navigate = useNavigate()
  const { user, logout } = useAuth()

  const pageTitle = pageTitles[location.pathname] || 'TrailBlaze'

  async function handleLogout() {
    try {
      await logout()
    } finally {
      navigate('/login', { replace: true })
    }
  }

  return (
    <div className="app-shell">
      <Sidebar
        collapsed={collapsed}
        onToggle={() => setCollapsed((previous) => !previous)}
      />

      <div className="main-panel">
        <header className="topbar">
          <div className="topbar-heading">
            <span className="topbar-eyebrow">YOUR CAREER WORKSPACE</span>
            <h1>{pageTitle}</h1>
          </div>

          <div className="topbar-actions">
            <button
              className="icon-button notification-button"
              aria-label="Notifications"
              title="Notifications"
            >
              <Bell size={19} />
            </button>

            <div className="account-menu">
              <button
                className="account-menu-trigger"
                type="button"
                aria-label="Open account menu"
                aria-expanded={menuOpen}
                onClick={() => setMenuOpen((previous) => !previous)}
              >
                <span className="topbar-avatar">TB</span>
                <ChevronDown size={15} />
              </button>

              {menuOpen && (
                <div className="account-dropdown">
                  <div className="account-dropdown-info">
                    <span className="account-dropdown-name">
                      {user?.fullName || 'TrailBlaze Member'}
                    </span>
                    <span className="account-dropdown-email">
                      {user?.email || ''}
                    </span>
                  </div>

                  <div className="account-dropdown-divider" />

                  <Link
                    to="/profile"
                    className="account-dropdown-link"
                    onClick={() => setMenuOpen(false)}
                  >
                    <UserRound size={17} />
                    Your Profile
                  </Link>

                  <button
                    type="button"
                    className="account-dropdown-link account-logout"
                    onClick={handleLogout}
                  >
                    <LogOut size={17} />
                    Sign out
                  </button>
                </div>
              )}
            </div>
          </div>
        </header>

        <main className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}

export default AppLayout
