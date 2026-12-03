import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
  useParams
} from 'react-router-dom'

import { AuthProvider } from './context/AuthProvider'
import ProtectedRoute from './components/ProtectedRoute'
import Layout from './components/Layout'

import Login from './pages/Login'
import Register from './pages/Register'
import VerifyEmail from './pages/VerifyEmail'
import ResendVerification from './pages/ResendVerification'
import Dashboard from './pages/Dashboard'
import Goals from './pages/Goals'
import GoalDetails from './pages/GoalDetails'
import Practice from './pages/Practice'
import PracticeTopic from './pages/PracticeTopic'
import Mistakes from './pages/Mistakes'
import Revisions from './pages/Revisions'
import Journal from './pages/Journal'

function PracticeTopicRoute() {
  const { topicId } = useParams()
  return <PracticeTopic key={topicId} />
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>

          <Route path="/login" element={<Login />} />

          <Route path="/register" element={<Register />} />

          <Route
            path="/verify-email"
            element={<VerifyEmail />}
          />

          <Route
            path="/resend-verification"
            element={<ResendVerification />}
          />

          <Route
            element={
              <ProtectedRoute>
                <Layout />
              </ProtectedRoute>
            }
          >

            <Route
              path="/"
              element={<Navigate to="/dashboard" replace />}
            />

            <Route
              path="/dashboard"
              element={<Dashboard />}
            />

            <Route
              path="/goals"
              element={<Goals />}
            />

            <Route
              path="/goals/:id"
              element={<GoalDetails />}
            />

            <Route
              path="/goals/:goalId/mistakes"
              element={<Mistakes />}
            />

            <Route
              path="/practice"
              element={<Practice />}
            />

            <Route
              path="/practice/topics/:topicId"
              element={<PracticeTopicRoute />}
            />

            <Route
              path="/revisions"
              element={<Revisions />}
            />

            <Route
              path="/journal"
              element={<Journal />}
            />

          </Route>

          <Route
            path="*"
            element={<Navigate to="/" replace />}
          />

        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}