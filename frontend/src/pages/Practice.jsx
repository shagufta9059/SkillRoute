import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'

export default function Practice() {
  const [topics, setTopics] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/practice/topics')
      .then(setTopics)
      .catch(() => setError('Unable to load practice topics'))
      .finally(() => setLoading(false))
  }, [])

  return (
    <div className="max-w-7xl mx-auto">

      <h1 className="text-3xl font-bold text-slate-900">
        DSA practice
      </h1>

      <p className="text-slate-500 mt-2 mb-8">
        Master data structures and algorithms, one topic at a time.
      </p>

      {error && (
        <p role="alert" className="text-red-600 mb-4">
          {error}
        </p>
      )}

      {loading && <p>Loading topics...</p>}

      {!loading && !error && (
        <div className="bg-white border border-slate-200 rounded-xl p-6 mb-6">

          <h2 className="text-xl font-semibold">
            Interview preparation roadmap
          </h2>

          <p className="text-slate-500 mt-2">
            {topics.length} topics · 150 coding problems
          </p>

          <p className="text-green-600 mt-2">
            {topics.filter(topic => topic.progress === 100).length}
            {' '}topics mastered
          </p>

        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-5">

        {topics.map(topic => (
          <Link
            key={topic.id}
            to={`/practice/topics/${topic.id}`}
            className="bg-white border border-slate-200 rounded-xl p-6 hover:border-indigo-500 transition"
          >

            <p className="text-sm text-slate-400">
              Topic {topic.sequenceOrder}
            </p>

            <h2 className="text-xl font-bold mt-2">
              {topic.name}
            </h2>

            <div className="flex justify-between text-sm mt-5">
              <span>Progress</span>
              <span>{topic.progress}%</span>
            </div>

            <div className="h-2 bg-slate-200 rounded-full mt-2 overflow-hidden">
              <div
                className="h-full bg-indigo-600"
                style={{ width: `${topic.progress}%` }}
              />
            </div>

            <p className="text-indigo-600 font-medium mt-5">
              {topic.progress === 100
                ? 'Review topic'
                : topic.progress > 0
                  ? 'Continue practice'
                  : 'Start practice'}
              {' →'}
            </p>

          </Link>
        ))}

      </div>

    </div>
  )
}