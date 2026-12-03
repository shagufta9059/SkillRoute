import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'

export default function Register() {
  const [form, setForm] = useState({
    username: '',
    email: '',
    password: ''
  })

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [registered, setRegistered] = useState(false)

  function handleChange(e) {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      await api.post('/auth/register', form)

      setForm(previous => ({
        ...previous,
        password: ''
      }))

      setRegistered(true)
    } catch {
      setError(
        'Registration failed. Check your details or try another username or email.'
      )
    } finally {
      setLoading(false)
    }
  }

  if (registered) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-100 p-4">
        <div className="bg-white p-8 rounded-xl shadow-md w-full max-w-md">

          <h1 className="text-3xl font-bold text-indigo-600 mb-6">
            SkillRoute
          </h1>

          <h2 className="text-xl font-semibold text-green-600 mb-4">
            Account created successfully
          </h2>

          <p className="text-slate-600 mb-4">
            Check your inbox for a verification email at:
          </p>

          <p className="font-semibold break-all mb-4">
            {form.email}
          </p>

          <p className="text-slate-600 mb-6">
            Open the verification link and confirm your
            email address before logging in.
          </p>

          <Link
            to="/login"
            className="block text-center bg-indigo-600 text-white p-3 rounded-lg hover:bg-indigo-700"
          >
            Go to login
          </Link>

          <p className="mt-5 text-center text-sm">
            Didn't receive an email?{' '}
            <Link
              to="/resend-verification"
              className="text-indigo-600 font-semibold"
            >
              Resend verification
            </Link>
          </p>

        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-100 p-4">
      <form
        onSubmit={handleSubmit}
        className="bg-white p-8 rounded-xl shadow-md w-full max-w-md"
      >
        <h1 className="text-3xl font-bold text-indigo-600 mb-2">
          SkillRoute
        </h1>

        <h2 className="text-xl font-semibold mb-6">
          Create your account
        </h2>

        {error && (
          <p role="alert" className="text-red-600 mb-4">
            {error}
          </p>
        )}

        <label htmlFor="username">Username</label>

        <input
          id="username"
          name="username"
          value={form.username}
          onChange={handleChange}
          autoComplete="username"
          minLength={3}
          maxLength={30}
          className="w-full border rounded-lg p-3 mt-1 mb-4"
          required
        />

        <label htmlFor="email">Email</label>

        <input
          id="email"
          name="email"
          type="email"
          value={form.email}
          onChange={handleChange}
          autoComplete="email"
          maxLength={254}
          className="w-full border rounded-lg p-3 mt-1 mb-4"
          required
        />

        <label htmlFor="password">Password</label>

        <input
          id="password"
          name="password"
          type="password"
          value={form.password}
          onChange={handleChange}
          autoComplete="new-password"
          minLength={8}
          maxLength={72}
          className="w-full border rounded-lg p-3 mt-1 mb-4"
          required
        />

        <button
          type="submit"
          disabled={loading}
          className="w-full bg-indigo-600 text-white p-3 rounded-lg hover:bg-indigo-700 disabled:opacity-50"
        >
          {loading ? 'Creating account...' : 'Register'}
        </button>

        <p className="mt-5 text-center text-sm">
          Already have an account?{' '}
          <Link to="/login" className="text-indigo-600 font-semibold">
            Login
          </Link>
        </p>

      </form>
    </div>
  )
}