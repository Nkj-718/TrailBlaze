
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import AppLayout from './components/layout/AppLayout'
import PlaceholderPage from './pages/PlaceholderPage'
import ResumePage from './pages/Resume/ResumePage'

const pages = [
  {
    path: 'profile',
    title: 'Your Profile',
    description: 'Manage your personal information, education, experience and career preferences.',
  },
  {
    path: 'dashboard',
    title: 'Your Career Dashboard',
    description: 'Track your skill development, career readiness, roadmap progress and opportunities.',
  },
  {
    path: 'roadmap',
    title: 'Your Interactive Roadmap',
    description: 'Explore your career learning path, skill dependencies and learning milestones.',
  },
  {
    path: 'mentor',
    title: 'AI Career Mentor',
    description: 'Get guidance, ask career questions and receive personalized recommendations.',
  },
  {
    path: 'mentor/market-insights',
    title: 'Career Market Insights',
    description: 'Explore in-demand skills, job-market trends and emerging career opportunities.',
  },
  {
    path: 'resume/review',
    title: 'Resume Review',
    description: 'Compare your resume against a job description and identify areas for improvement.',
  },
  {
    path: 'resources',
    title: 'Learning Resources',
    description: 'Discover learning materials that help you close your skill gaps.',
  },
  {
    path: 'preparation/mock-tests',
    title: 'Mock Tests',
    description: 'Practice your technical and professional skills through assessments.',
  },
  {
    path: 'preparation/interview',
    title: 'AI Interview Practice',
    description: 'Prepare for interviews with guided questions and structured feedback.',
  },
  {
    path: 'settings',
    title: 'Settings',
    description: 'Manage your application preferences and account settings.',
  },
]

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<AppLayout />}>
          <Route index element={<Navigate to="/dashboard" replace />} />

          <Route path="resume" element={<ResumePage />} />

          {pages.map((page) => (
            <Route
              key={page.path}
              path={page.path}
              element={
                <PlaceholderPage
                  title={page.title}
                  description={page.description}
                />
              }
            />
          ))}

          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

export default App
