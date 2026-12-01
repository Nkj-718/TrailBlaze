
import { useState } from 'react'
import { NavLink, useLocation } from 'react-router-dom'
import {
  UserRound,
  LayoutDashboard,
  Route,
  MessageCircle,
  FileUser,
  Library,
  GraduationCap,
  Settings,
  BookOpenCheck,
  Mic,
  ChartNoAxesCombined,
  ChevronDown,
  PanelLeftClose,
  PanelLeftOpen,
  Mountain,
} from 'lucide-react'

const navigation = [
  {
    label: 'Profile',
    path: '/profile',
    icon: UserRound,
  },
  {
    label: 'Dashboard',
    path: '/dashboard',
    icon: LayoutDashboard,
  },
  {
    label: 'My Roadmap',
    path: '/roadmap',
    icon: Route,
  },
  {
    label: 'Career Mentor',
    icon: MessageCircle,
    children: [
      { label: 'AI Career Mentor', path: '/mentor', icon: MessageCircle },
      {
        label: 'Career Market Insights',
        path: '/mentor/market-insights',
        icon: ChartNoAxesCombined,
      },
    ],
  },
  {
    label: 'Resume',
    path: '/resume',
    icon: FileUser,
  },
  {
    label: 'Resources',
    path: '/resources',
    icon: Library,
  },
  {
    label: 'Preparation',
    icon: GraduationCap,
    children: [
      {
        label: 'Mock Tests',
        path: '/preparation/mock-tests',
        icon: BookOpenCheck,
      },
      {
        label: 'AI Interview',
        path: '/preparation/interview',
        icon: Mic,
      },
    ],
  },
]

function Sidebar({ collapsed, onToggle }) {
  const location = useLocation()

  const [expandedGroups, setExpandedGroups] = useState({
    'Career Mentor': true,
    Preparation: true,
  })

  const toggleGroup = (label) => {
    setExpandedGroups((previous) => ({
      ...previous,
      [label]: !previous[label],
    }))
  }

  const isGroupActive = (item) =>
    item.children?.some((child) =>
      location.pathname === child.path ||
      location.pathname.startsWith(`${child.path}/`)
    )

  return (
    <aside className={`sidebar ${collapsed ? 'sidebar-collapsed' : ''}`}>
      <div className="sidebar-brand">
        <div className="brand-mark">
          <Mountain size={21} />
        </div>

        {!collapsed && <span className="brand-name">TrailBlaze</span>}

        <button
          className="icon-button sidebar-toggle"
          onClick={onToggle}
          aria-label={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
          title={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
        >
          {collapsed ? (
            <PanelLeftOpen size={19} />
          ) : (
            <PanelLeftClose size={19} />
          )}
        </button>
      </div>

      <nav className="sidebar-navigation" aria-label="Main navigation">
        {navigation.map((item) => {
          const Icon = item.icon

          if (!item.children) {
            return (
              <NavLink
                key={item.label}
                to={item.path}
                title={collapsed ? item.label : undefined}
                className={({ isActive }) =>
                  `nav-link ${isActive ? 'nav-link-active' : ''}`
                }
              >
                <Icon size={19} />
                {!collapsed && <span>{item.label}</span>}
              </NavLink>
            )
          }

          const expanded = expandedGroups[item.label]
          const active = isGroupActive(item)

          return (
            <div className="nav-group" key={item.label}>
              <button
                className={`nav-link nav-group-button ${
                  active ? 'nav-link-active' : ''
                }`}
                onClick={() => {
                  if (collapsed) {
                    onToggle()
                    setExpandedGroups((previous) => ({
                      ...previous,
                      [item.label]: true,
                    }))
                  } else {
                    toggleGroup(item.label)
                  }
                }}
                title={collapsed ? item.label : undefined}
                aria-expanded={!collapsed && expanded}
              >
                <Icon size={19} />

                {!collapsed && (
                  <>
                    <span>{item.label}</span>
                    <ChevronDown
                      className={`group-chevron ${
                        expanded ? 'group-chevron-open' : ''
                      }`}
                      size={15}
                    />
                  </>
                )}
              </button>

              {!collapsed && expanded && (
                <div className="nav-children">
                  {item.children.map((child) => {
                    const ChildIcon = child.icon

                    return (
                      <NavLink
                        key={child.path}
                        to={child.path}
                        className={({ isActive }) =>
                          `nav-child-link ${
                            isActive ? 'nav-child-active' : ''
                          }`
                        }
                      >
                        <ChildIcon size={16} />
                        <span>{child.label}</span>
                      </NavLink>
                    )
                  })}
                </div>
              )}
            </div>
          )
        })}
      </nav>

      <div className="sidebar-bottom">
        <NavLink
          to="/settings"
          className={({ isActive }) =>
            `nav-link ${isActive ? 'nav-link-active' : ''}`
          }
          title={collapsed ? 'Settings' : undefined}
        >
          <Settings size={19} />
          {!collapsed && <span>Settings</span>}
        </NavLink>

        <div className="sidebar-user">
          <div className="user-avatar">TB</div>

          {!collapsed && (
            <div className="user-details">
              <span className="user-name">Your Profile</span>
              <span className="user-caption">
                Career journey starts here
              </span>
            </div>
          )}
        </div>
      </div>
    </aside>
  )
}

export default Sidebar
