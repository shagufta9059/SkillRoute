import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api, getErrorMessage } from '../services/api'

export default function VerifyEmail() {
  const [token] = useState(() =>
    new URLSearchParams(window.location.hash.slice(1)).get('token')
  )

  const [verified, setVerified] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const validToken = /^[A-Za-z0-9_-]{43}$/.test(token || '')

  async function handleVerify() {
    if (loading || verified || !validToken) return

    setError('')
    setLoading(true)

    try {
      await api.post('/auth/verify-email', { token })

      setVerified(true)

      window.history.replaceState(
        window.history.state,
        '',
        window.location.pathname
      )

    } catch (error) {
      setError(
        getErrorMessage(
          error,
          'Verification failed. The link may be expired or already used.'
        )
      )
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

        {verified ? (
          <>
            <h2 className="text-xl font-semibold text-green-600 mb-4">
              Email verified successfully
            </h2>

            <p className="text-slate-600 mb-6">
              Your email address has been verified.
              You can now log in to your account.
            </p>

            <Link
              to="/login"
              className="block text-center bg-indigo-600 text-white p-3 rounded-lg hover:bg-indigo-700"
            >
              Continue to login
            </Link>
          </>
        ) : (
          <>
            <h2 className="text-xl font-semibold mb-4">
              Verify your email
            </h2>

            {!validToken ? (
              <p role="alert" className="text-red-600 mb-4">
                Invalid verification link.
                Please request a new email.
              </p>
            ) : (
              <>
                <p className="text-slate-600 mb-6">
                  Confirm your email address to activate
                  your SkillRoute account.
                </p>

                {error && (
                  <p role="alert" className="text-red-600 mb-4">
                    {error}
                  </p>
                )}

                <button
                  type="button"
                  onClick={handleVerify}
                  disabled={loading}
                  className="w-full bg-indigo-600 text-white p-3 rounded-lg hover:bg-indigo-700 disabled:opacity-50"
                >
                  {loading ? 'Verifying...' : 'Verify email address'}
                </button>
              </>
            )}

            <p className="mt-5 text-center text-sm">
              <Link
                to="/resend-verification"
                className="text-indigo-600 font-semibold"
              >
                Request a new verification email
              </Link>
            </p>
          </>
        )}
      </div>
    </div>
  )
}