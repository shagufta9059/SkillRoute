import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../services/api'

const statuses = [
  { value: 'NOT_STARTED', label: 'Not started' },
  { value: 'SOLVED_WITH_HELP', label: 'Solved with help' },
  { value: 'SOLVED_INDEPENDENTLY', label: 'Solved independently' },
  { value: 'NEEDS_REVISION', label: 'Needs revision' }
]

const difficultyColors = {
  EASY: 'text-green-600 bg-green-50',
  MEDIUM: 'text-amber-600 bg-amber-50',
  HARD: 'text-red-600 bg-red-50'
}

export default function PracticeTopic() {
  const { topicId } = useParams()

  const [topic, setTopic] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [filter, setFilter] = useState('ALL')

  useEffect(() => {
    let active = true

    api.get(`/practice/topics/${topicId}`)
      .then(data => {
        if (active) setTopic(data)
      })
      .catch(() => {
        if (active) setError('Unable to load practice topic')
      })

    return () => {
      active = false
    }
  }, [topicId])

  async function updateProgress(problemId, status) {
    setError('')
    setBusy(true)

    try {
      await api.put(`/practice/progress/${problemId}`, {
        status
      })

      const data = await api.get(`/practice/topics/${topicId}`)
      setTopic(data)

    } catch {
      setError('Unable to update progress')
    } finally {
      setBusy(false)
    }
  }

  if (!topic) {
    return (
      <div>
        <Link to="/practice" className="text-indigo-600">
          ← Back to topics
        </Link>

        <p className="mt-4">
          {error || 'Loading topic...'}
        </p>
      </div>
    )
  }

  const solvedCount = topic.problems.filter(
    problem => problem.status === 'SOLVED_INDEPENDENTLY'
  ).length

  const visibleProblems = filter === 'ALL'
    ? topic.problems
    : topic.problems.filter(problem => problem.status === filter)

  return (
    <div className="max-w-7xl mx-auto">

      <Link to="/practice" className="text-indigo-600">
        ← Back to topics
      </Link>

      <h1 className="text-3xl font-bold mt-4">
        {topic.name}
      </h1>

      <p className="text-slate-500 mt-2">
        Practice problems and track your understanding.
      </p>

      {error && (
        <p role="alert" className="text-red-600 mt-4">
          {error}
        </p>
      )}

      <div className="bg-white border border-slate-200 rounded-xl p-6 mt-6">

        <div className="flex justify-between">
          <h2 className="font-semibold">Topic progress</h2>
          <span>{topic.progressPercentage}%</span>
        </div>

        <div className="h-3 bg-slate-200 rounded-full mt-3 overflow-hidden">
          <div
            className="h-full bg-indigo-600"
            style={{ width: `${topic.progressPercentage}%` }}
          />
        </div>

        <p className="text-sm text-slate-500 mt-3">
          {solvedCount} / {topic.problems.length}
          {' '}problems solved independently
        </p>

      </div>

      {topic.nextProblem && (
        <div className="bg-indigo-50 border border-indigo-200 rounded-xl p-6 mt-6">

          <p className="text-sm font-semibold text-indigo-600">
            Recommended next problem
          </p>

          <h2 className="text-xl font-bold mt-2">
            {topic.nextProblem.title}
          </h2>

          <a
            href={topic.nextProblem.practiceUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="inline-block bg-indigo-600 text-white px-5 py-3 rounded-lg mt-4"
          >
            Solve problem ↗
          </a>

        </div>
      )}

      {topic.revisionProblems.length > 0 && (
        <div className="bg-amber-50 border border-amber-200 rounded-xl p-6 mt-6">

          <h2 className="text-lg font-semibold text-amber-800">
            Problems to revise
          </h2>

          <div className="space-y-3 mt-4">

            {topic.revisionProblems.map(problem => (
              <a
                key={problem.id}
                href={problem.practiceUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="block text-amber-800 hover:underline"
              >
                {problem.title} ↗
              </a>
            ))}

          </div>

        </div>
      )}

      <div className="bg-white border border-slate-200 rounded-xl mt-6">

        <div className="p-6 flex flex-wrap items-center justify-between gap-4">

          <h2 className="text-xl font-semibold">
            Practice problems
          </h2>

          <select
            value={filter}
            onChange={e => setFilter(e.target.value)}
            aria-label="Filter problems"
            className="border border-slate-300 rounded-lg p-2"
          >
            <option value="ALL">All problems</option>

            {statuses.map(status => (
              <option key={status.value} value={status.value}>
                {status.label}
              </option>
            ))}
          </select>

        </div>

        <div className="overflow-x-auto">

          <table className="w-full text-left">

            <thead className="bg-slate-50 text-slate-500 text-sm">
              <tr>
                <th className="p-4">Problem</th>
                <th className="p-4">Difficulty</th>
                <th className="p-4">Learning status</th>
              </tr>
            </thead>

            <tbody>

              {visibleProblems.map(problem => (
                <tr
                  key={problem.id}
                  className="border-t border-slate-100"
                >

                  <td className="p-4">

                    <a
                      href={problem.practiceUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="font-medium text-slate-900 hover:text-indigo-600"
                    >
                      {problem.problemNumber}. {problem.title} ↗
                    </a>

                  </td>

                  <td className="p-4">

                    <span className={`text-xs px-3 py-1 rounded-full ${
                      difficultyColors[problem.difficulty] || ''
                    }`}>
                      {problem.difficulty}
                    </span>

                  </td>

                  <td className="p-4">

                    <select
                      value={problem.status}
                      disabled={busy}
                      aria-label={`Status of ${problem.title}`}
                      onChange={e =>
                        updateProgress(problem.id, e.target.value)
                      }
                      className="border border-slate-300 rounded-lg p-2 text-sm disabled:opacity-50"
                    >

                      {statuses.map(status => (
                        <option
                          key={status.value}
                          value={status.value}
                        >
                          {status.label}
                        </option>
                      ))}

                    </select>

                  </td>

                </tr>
              ))}

            </tbody>

          </table>

          {visibleProblems.length === 0 && (
            <p className="text-slate-500 p-6">
              No problems match this filter.
            </p>
          )}

        </div>

      </div>

      {topic.nextTopic && (
        <div className="bg-green-50 border border-green-200 rounded-xl p-6 mt-6">

          <h2 className="text-xl font-semibold text-green-700">
            Topic mastered!
          </h2>

          <p className="text-slate-600 mt-2">
            Continue your learning journey.
          </p>

          <Link
            to={`/practice/topics/${topic.nextTopic.id}`}
            className="inline-block bg-green-600 text-white px-5 py-3 rounded-lg mt-4"
          >
            Next: {topic.nextTopic.name} →
          </Link>

        </div>
      )}

    </div>
  )
}