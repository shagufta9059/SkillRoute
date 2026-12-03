import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'

const emptyForm = {
  title: '',
  description: '',
  targetDate: '',
  status: 'NOT_STARTED'
}

export default function Goals() {
  const [goals, setGoals] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  async function loadGoals() {
    const data = await api.get('/goals')
    setGoals(data)
  }

  useEffect(() => {
    api.get('/goals')
      .then(setGoals)
      .catch(() => setError('Unable to load goals'))
      .finally(() => setLoading(false))
  }, [])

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

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSaving(true)

    const payload = {
      ...form,
      targetDate: form.targetDate || null
    }

    try {
      if (editingId !== null) {
        await api.put(`/goals/${editingId}`, payload)
      } else {
        await api.post('/goals', payload)
      }

      resetForm()
      await loadGoals()
    } catch {
      setError('Unable to save goal')
    } finally {
      setSaving(false)
    }
  }

  function editGoal(goal) {
    setEditingId(goal.id)

    setForm({
      title: goal.title,
      description: goal.description || '',
      targetDate: goal.targetDate || '',
      status: goal.status
    })
  }

  async function deleteGoal(id) {
    if (!window.confirm('Delete this goal and its related learning data?')) {
      return
    }

    setError('')

    try {
      await api.delete(`/goals/${id}`)
      await loadGoals()

      if (editingId === id) {
        resetForm()
      }
    } catch {
      setError('Unable to delete goal')
    }
  }

  return (
    <div className="max-w-6xl mx-auto">

      <h1 className="text-3xl font-bold text-slate-900">
        Learning goals
      </h1>

      <p className="text-slate-500 mt-2 mb-6">
        Define your goals and track your progress.
      </p>

      {error && (
        <p role="alert" className="text-red-600 mb-4">
          {error}
        </p>
      )}

      <form
        onSubmit={handleSubmit}
        className="bg-white rounded-xl border border-slate-200 p-6 mb-8"
      >
        <h2 className="text-xl font-semibold mb-4">
          {editingId !== null ? 'Edit goal' : 'Create a goal'}
        </h2>

        <input
          name="title"
          placeholder="Goal title"
          aria-label="Goal title"
          value={form.title}
          onChange={handleChange}
          maxLength={150}
          required
          className="w-full border border-slate-300 rounded-lg p-3 mb-4"
        />

        <textarea
          name="description"
          placeholder="What do you want to achieve?"
          aria-label="Goal description"
          value={form.description}
          onChange={handleChange}
          maxLength={2000}
          rows={3}
          className="w-full border border-slate-300 rounded-lg p-3 mb-4"
        />

        <label className="block text-sm mb-2">
          Target date
        </label>

        <input
          type="date"
          name="targetDate"
          aria-label="Target date"
          value={form.targetDate}
          onChange={handleChange}
          className="w-full border border-slate-300 rounded-lg p-3 mb-4"
        />

        {editingId !== null && (
          <select
            name="status"
            aria-label="Goal status"
            value={form.status}
            onChange={handleChange}
            className="w-full border border-slate-300 rounded-lg p-3 mb-4"
          >
            <option value="NOT_STARTED">Not started</option>
            <option value="IN_PROGRESS">In progress</option>
            <option value="COMPLETED">Completed</option>
          </select>
        )}

        <div className="flex gap-3">
          <button
            disabled={saving}
            className="bg-indigo-600 text-white px-5 py-3 rounded-lg disabled:opacity-50"
          >
            {saving
              ? 'Saving...'
              : editingId !== null
                ? 'Update goal'
                : 'Create goal'}
          </button>

          {editingId !== null && (
            <button
              type="button"
              onClick={resetForm}
              className="bg-slate-200 px-5 py-3 rounded-lg"
            >
              Cancel
            </button>
          )}
        </div>

      </form>

      {loading && <p>Loading goals...</p>}

      {!loading && goals.length === 0 && !error && (
        <p className="text-slate-500">
          No goals yet. Create your first learning goal.
        </p>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">

        {goals.map(goal => (
          <div
            key={goal.id}
            className="bg-white rounded-xl border border-slate-200 p-6"
          >
            <h2 className="text-xl font-bold break-words">
              {goal.title}
            </h2>

            <p className="text-slate-500 mt-2 break-words">
              {goal.description}
            </p>

            <p className="text-sm mt-3">
              Status: {goal.status.replaceAll('_', ' ')}
            </p>

            <p className="text-sm mt-2">
              Target: {goal.targetDate || 'Not set'}
            </p>

            <div className="flex justify-between mt-5 text-sm">
              <span>Progress</span>
              <span>{goal.progress}%</span>
            </div>

            <div className="bg-slate-200 rounded-full h-2 mt-2 overflow-hidden">
              <div
                className="bg-indigo-600 h-full"
                style={{ width: `${goal.progress}%` }}
              />
            </div>

            <p className="text-sm text-slate-500 mt-2">
              {goal.completedTasks} / {goal.totalTasks} tasks completed
            </p>

            <div className="flex flex-wrap gap-3 mt-5">

              <Link
                to={`/goals/${goal.id}`}
                className="bg-indigo-600 text-white px-4 py-2 rounded-lg"
              >
                Open roadmap
              </Link>

              <button
                onClick={() => editGoal(goal)}
                className="bg-slate-100 px-4 py-2 rounded-lg"
              >
                Edit
              </button>

              <button
                onClick={() => deleteGoal(goal.id)}
                className="text-red-600 px-4 py-2"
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