import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'

export default function Revisions() {
  const [revisions, setRevisions] = useState([])
  const [revealed, setRevealed] = useState({})
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    api.get('/mistakes/revisions')
      .then(setRevisions)
      .catch(() => setError('Unable to load revisions'))
      .finally(() => setLoading(false))
  }, [])

  function revealCorrection(id) {
    setRevealed(prev => ({
      ...prev,
      [id]: true
    }))
  }

  async function reviewMistake(id, understood) {
    setError('')
    setMessage('')
    setBusy(true)

    try {
      await api.put(`/mistakes/${id}/review`, {
        understood
      })

      const data = await api.get('/mistakes/revisions')
      setRevisions(data)

      setRevealed(prev => ({
        ...prev,
        [id]: false
      }))

      setMessage(
        understood
          ? 'Revision completed successfully.'
          : 'Keep practicing. Your next revision is scheduled for tomorrow.'
      )

    } catch {
      setError('Unable to complete revision. Please try again.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="max-w-5xl mx-auto">

      <h1 className="text-3xl font-bold">
        Spaced revision
      </h1>

      <p className="text-slate-500 mt-2 mb-6">
        Strengthen your understanding by revisiting mistakes.
      </p>

      <div className="bg-white border border-slate-200 rounded-xl p-6 mb-6">

        <p className="text-slate-500">
          Revisions due today
        </p>

        <h2 className="text-4xl font-bold text-indigo-600 mt-2">
          {loading ? '—' : revisions.length}
        </h2>

      </div>

      {error && (
        <p role="alert" className="text-red-600 mb-4">
          {error}
        </p>
      )}

      {message && (
        <p role="status" className="text-green-600 mb-4">
          {message}
        </p>
      )}

      {loading && <p>Loading revisions...</p>}

      {!loading && revisions.length === 0 && !error && (
        <div className="bg-white border border-slate-200 rounded-xl p-10 text-center">

          <h2 className="text-2xl font-semibold">
            You're all caught up!
          </h2>

          <p className="text-slate-500 mt-3">
            No revisions are currently due.
          </p>

          <Link
            to="/goals"
            className="inline-block bg-indigo-600 text-white px-5 py-3 rounded-lg mt-5"
          >
            Continue learning
          </Link>

        </div>
      )}

      <div className="space-y-6">

        {revisions.map(item => (
          <div
            key={item.id}
            className="bg-white border border-slate-200 rounded-xl p-6"
          >

            <Link
              to={`/goals/${item.goalId}`}
              className="text-sm text-indigo-600"
            >
              {item.goalTitle}
            </Link>

            <h2 className="text-xl font-bold mt-2">
              {item.concept}
            </h2>

            <p className="text-sm text-slate-500 mt-2">
              Successful revisions: {item.revisionCount} / 4
            </p>

            <div className="h-2 bg-slate-200 rounded-full mt-3 overflow-hidden">

              <div
                className="h-full bg-indigo-600"
                style={{
                  width: `${Math.min(item.revisionCount / 4 * 100, 100)}%`
                }}
              />

            </div>

            <div className="bg-red-50 rounded-lg p-4 mt-5">

              <h3 className="font-semibold text-red-700">
                Your previous mistake
              </h3>

              <p className="mt-2 whitespace-pre-wrap break-words">
                {item.mistake}
              </p>

            </div>

            {!revealed[item.id] ? (
              <div className="mt-5">

                <p className="text-slate-600 mb-4">
                  Can you recall the correct approach without looking?
                </p>

                <button
                  onClick={() => revealCorrection(item.id)}
                  className="bg-indigo-600 text-white px-5 py-3 rounded-lg"
                >
                  Reveal correction
                </button>

              </div>
            ) : (
              <>

                <div className="bg-green-50 rounded-lg p-4 mt-5">

                  <h3 className="font-semibold text-green-700">
                    Correct understanding
                  </h3>

                  <p className="mt-2 whitespace-pre-wrap break-words">
                    {item.correction}
                  </p>

                </div>

                <p className="font-medium mt-5">
                  Did you remember the correct approach?
                </p>

                <div className="flex flex-wrap gap-3 mt-4">

                  <button
                    disabled={busy}
                    onClick={() => reviewMistake(item.id, true)}
                    className="bg-green-600 text-white px-5 py-3 rounded-lg disabled:opacity-50"
                  >
                    Yes, I understood
                  </button>

                  <button
                    disabled={busy}
                    onClick={() => reviewMistake(item.id, false)}
                    className="bg-amber-500 text-white px-5 py-3 rounded-lg disabled:opacity-50"
                  >
                    Need more practice
                  </button>

                </div>

              </>
            )}

          </div>
        ))}

      </div>

    </div>
  )
}