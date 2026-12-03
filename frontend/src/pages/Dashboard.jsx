import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'

export default function Dashboard() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/dashboard')
      .then(setData)
      .catch(() => setError('Unable to load dashboard'))
  }, [])

  const stats = [
    { label: 'Active goals', value: data?.activeGoals },
    { label: 'Total tasks', value: data?.totalTasks },
    { label: 'Completed tasks', value: data?.completedTasks },
    { label: 'Due revisions', value: data?.dueRevisions },
    { label: 'Solved problems', value: data?.solvedProblems },
    { label: 'Total problems', value: data?.totalProblems }
  ]

  return (
    <div className="max-w-7xl mx-auto">

      <h1 className="text-3xl font-bold text-slate-900">
        Dashboard
      </h1>

      <p className="text-slate-500 mt-2 mb-8">
        Track your learning and build real skills.
      </p>

      {error && (
        <p role="alert" className="text-red-600">{error}</p>
      )}

      {!data && !error && <p>Loading dashboard...</p>}

      {data && (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-5">

            {stats.map(stat => (
              <div
                key={stat.label}
                className="bg-white rounded-xl border border-slate-200 p-6"
              >
                <p className="text-slate-500">
                  {stat.label}
                </p>

                <h2 className="text-3xl font-bold mt-2">
                  {stat.value}
                </h2>
              </div>
            ))}

          </div>

          <div className="bg-white rounded-xl border border-slate-200 p-6 mt-6">
            <h2 className="text-xl font-semibold">
              Next practice problem
            </h2>

            <p className="text-indigo-600 mt-3">
              {data.nextProblemTitle || 'No pending practice problem'}
            </p>
          </div>

          <Link
            to="/goals"
            className="inline-block bg-indigo-600 text-white px-5 py-3 rounded-lg mt-6"
          >
            Manage learning goals
          </Link>
        </>
      )}

    </div>
  )
}