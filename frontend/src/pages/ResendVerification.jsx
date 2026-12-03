import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'

export default function ResendVerification() {
  const [email, setEmail] = useState('')
  const [loading, setLoading] = useState(false)
  const [submitted, setSubmitted] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      await api.post('/auth/resend-verification', {
        email: email.trim()
      })

      setSubmitted(true)
    } catch {
      setError('Unable to process your request. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-100 p-4">
      <div className="bg-white p-8 rounded-xl shadow-md w-full max-w-md">

        <h1 className="text-3xl font-bold text-indigo-600 mb-6">
          SkillRoute
        </h1>

        <h2 className="text-xl font-semibold mb-4">
          Resend verification email
        </h2>

        {submitted ? (
          <div role="status" className="bg-green-50 text-green-700 p-4 rounded-lg">
            <p>
              If your account is eligible, a verification
              email will be sent.
            </p>

            <p className="mt-2">
              Check your inbox and spam folder.
              Please wait before requesting another email.
            </p>
          </div>
        ) : (
          <form onSubmit={handleSubmit}>

            <p className="text-slate-600 mb-6">
              Enter your registered email address.
            </p>

            {error && (
              <p role="alert" className="text-red-600 mb-4">
                {error}
              </p>
            )}

            <label htmlFor="email">Email</label>

            <input
              id="email"
              type="email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              autoComplete="email"
              maxLength={254}
              className="w-full border rounded-lg p-3 mt-1 mb-4"
              required
            />

            <button
              type="submit"
              disabled={loading}
              className="w-full bg-indigo-600 text-white p-3 rounded-lg hover:bg-indigo-700 disabled:opacity-50"
            >
              {loading ? 'Submitting...' : 'Resend verification email'}
            </button>

          </form>
        )}

        <p className="mt-5 text-center text-sm">
          <Link
            to="/login"
            className="text-indigo-600 font-semibold"
          >
            Back to login
          </Link>
        </p>

      </div>
    </div>
  )
}