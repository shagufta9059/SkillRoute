import { useContext, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import { getErrorMessage } from '../services/api'

export default function Login() {
  const { login } = useContext(AuthContext)
  const navigate = useNavigate()

  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()

    if (loading) return

    setError('')
    setLoading(true)

    try {
      await login(username, password)
      navigate('/dashboard', { replace: true })

    } catch (error) {
      setError(
        getErrorMessage(
          error,
          'Login failed. Check your username, password and email verification status.'
        )
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-100 p-4">
      <form
        onSubmit={handleSubmit}
        className="bg-white p-8 rounded-xl shadow-md w-full max-w-md"
      >
        <h1 className="text-3xl font-bold text-indigo-600">
          SkillRoute
        </h1>

        <p className="text-slate-500 mt-2 mb-6">
          Turn learning into real skills.
        </p>

        <h2 className="text-xl font-semibold mb-4">
          Welcome back
        </h2>

        {error && (
          <p role="alert" className="text-red-600 mb-4">
            {error}
          </p>
        )}

        <label htmlFor="username">Username</label>

        <input
          id="username"
          type="text"
          value={username}
          onChange={e => setUsername(e.target.value)}
          autoComplete="username"
          className="w-full border rounded-lg p-3 mt-1 mb-4"
          required
        />

        <label htmlFor="password">Password</label>

        <input
          id="password"
          type="password"
          value={password}
          onChange={e => setPassword(e.target.value)}
          autoComplete="current-password"
          className="w-full border rounded-lg p-3 mt-1 mb-4"
          required
        />

        <button
          type="submit"
          disabled={loading}
          className="w-full bg-indigo-600 text-white p-3 rounded-lg hover:bg-indigo-700 disabled:opacity-50"
        >
          {loading ? 'Logging in...' : 'Login'}
        </button>

        <p className="mt-4 text-center text-sm">
          <Link
            to="/resend-verification"
            className="text-indigo-600 font-semibold"
          >
            Resend verification email
          </Link>
        </p>

        <p className="mt-5 text-center text-sm">
          Don't have an account?{' '}
          <Link
            to="/register"
            className="text-indigo-600 font-semibold"
          >
            Register
          </Link>
        </p>

        <p className="mt-6 pt-4 border-t border-slate-100 text-center text-sm text-slate-500">
          Built by{' '}
          <a
            href="https://github.com/shagufta9059/SkillRoute"
            target="_blank"
            rel="noopener noreferrer"
            className="font-semibold text-sky-500 hover:text-sky-600 hover:underline"
          >
            Shagufta
          </a>
        </p>

      </form>
    </div>
  )
}