
import { useState } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import Sidebar from './Sidebar'
import { Bell } from 'lucide-react'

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
  const location = useLocation()
  const pageTitle = pageTitles[location.pathname] || 'TrailBlaze'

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
            <div className="topbar-avatar">TB</div>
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
