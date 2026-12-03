import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../services/api'

const emptyForm = {
  concept: '',
  mistake: '',
  correction: ''
}

export default function Mistakes() {
  const { goalId } = useParams()

  const [mistakes, setMistakes] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    api.get(`/mistakes/goal/${goalId}`)
      .then(setMistakes)
      .catch(() => setError('Unable to load mistakes'))
      .finally(() => setLoading(false))
  }, [goalId])

  function handleChange(e) {
    setForm(prev => ({
      ...prev,
      [e.target.name]: e.target.value
    }))
  }

  function resetForm() {
    setForm(emptyForm)
    setEditingId(null)
  }

  async function loadMistakes() {
    const data = await api.get(`/mistakes/goal/${goalId}`)
    setMistakes(data)
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setBusy(true)

    try {
      if (editingId !== null) {
        await api.put(`/mistakes/${editingId}`, form)
      } else {
        await api.post(`/mistakes/goal/${goalId}`, form)
      }

      resetForm()
      await loadMistakes()
    } catch {
      setError('Unable to save mistake')
    } finally {
      setBusy(false)
    }
  }

  function editMistake(item) {
    setEditingId(item.id)

    setForm({
      concept: item.concept,
      mistake: item.mistake,
      correction: item.correction
    })

    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  async function deleteMistake(id) {
    if (!window.confirm('Delete this mistake?')) return

    setError('')
    setBusy(true)

    try {
      await api.delete(`/mistakes/${id}`)

      if (editingId === id) {
        resetForm()
      }

      await loadMistakes()
    } catch {
      setError('Unable to delete mistake')
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="max-w-5xl mx-auto">

      <Link
        to={`/goals/${goalId}`}
        className="text-indigo-600"
      >
        ← Back to roadmap
      </Link>

      <h1 className="text-3xl font-bold mt-4">
        Learning mistakes
      </h1>

      <p className="text-slate-500 mt-2 mb-6">
        Understand your mistakes and turn them into knowledge.
      </p>

      {error && (
        <p role="alert" className="text-red-600 mb-4">
          {error}
        </p>
      )}

      <form
        onSubmit={handleSubmit}
        className="bg-white border border-slate-200 rounded-xl p-6"
      >

        <h2 className="text-xl font-semibold mb-5">
          {editingId !== null ? 'Edit mistake' : 'Record a mistake'}
        </h2>

        <label className="block font-medium mb-2">
          Concept
        </label>

        <input
          name="concept"
          value={form.concept}
          onChange={handleChange}
          placeholder="Example: Linked list reversal"
          maxLength={150}
          required
          className="w-full border border-slate-300 rounded-lg p-3 mb-4"
        />

        <label className="block font-medium mb-2">
          What went wrong?
        </label>

        <textarea
          name="mistake"
          value={form.mistake}
          onChange={handleChange}
          placeholder="Explain your mistake"
          maxLength={3000}
          rows={4}
          required
          className="w-full border border-slate-300 rounded-lg p-3 mb-4"
        />

        <label className="block font-medium mb-2">
          Correct understanding
        </label>

        <textarea
          name="correction"
          value={form.correction}
          onChange={handleChange}
          placeholder="Explain the correct approach"
          maxLength={3000}
          rows={4}
          required
          className="w-full border border-slate-300 rounded-lg p-3 mb-4"
        />

        {editingId !== null && (
          <p className="text-sm text-amber-600 mb-4">
            Editing a mistake resets its revision schedule.
          </p>
        )}

        <div className="flex gap-3">

          <button
            disabled={busy}
            className="bg-indigo-600 text-white px-5 py-3 rounded-lg disabled:opacity-50"
          >
            {busy
              ? 'Saving...'
              : editingId !== null
                ? 'Update mistake'
                : 'Save mistake'}
          </button>

          {editingId !== null && (
            <button
              type="button"
              onClick={resetForm}
              disabled={busy}
              className="bg-slate-200 px-5 py-3 rounded-lg"
            >
              Cancel
            </button>
          )}

        </div>

      </form>

      <h2 className="text-xl font-semibold mt-8 mb-4">
        Recorded mistakes ({mistakes.length})
      </h2>

      {loading && <p>Loading mistakes...</p>}

      {!loading && mistakes.length === 0 && !error && (
        <p className="text-slate-500">
          No mistakes recorded yet.
        </p>
      )}

      <div className="space-y-5">

        {mistakes.map(item => (
          <div
            key={item.id}
            className="bg-white border border-slate-200 rounded-xl p-6"
          >

            <div className="flex justify-between items-start gap-4">

              <h3 className="text-xl font-bold break-words">
                {item.concept}
              </h3>

              <span className={
                item.mastered
                  ? 'text-green-600 text-sm'
                  : 'text-amber-600 text-sm'
              }>
                {item.mastered ? 'Mastered' : 'Learning'}
              </span>

            </div>

            <div className="bg-red-50 rounded-lg p-4 mt-4">

              <h4 className="font-semibold text-red-700">
                Mistake
              </h4>

              <p className="mt-2 text-slate-700 whitespace-pre-wrap break-words">
                {item.mistake}
              </p>

            </div>

            <div className="bg-green-50 rounded-lg p-4 mt-4">

              <h4 className="font-semibold text-green-700">
                Correction
              </h4>

              <p className="mt-2 text-slate-700 whitespace-pre-wrap break-words">
                {item.correction}
              </p>

            </div>

            <div className="mt-5 text-sm text-slate-500">

              <p>Successful revisions: {item.revisionCount} / 4</p>

              <p className="mt-2">
                Next revision: {
                  item.mastered
                    ? 'Completed'
                    : item.nextRevisionDate || 'Not scheduled'
                }
              </p>

            </div>

            <div className="flex gap-4 mt-5">

              <button
                disabled={busy}
                onClick={() => editMistake(item)}
                className="text-indigo-600"
              >
                Edit
              </button>

              <button
                disabled={busy}
                onClick={() => deleteMistake(item.id)}
                className="text-red-600"
              >
                Delete
              </button>

            </div>

          </div>
        ))}

      </div>

    </div>
  )
}