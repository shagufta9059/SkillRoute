import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../services/api'

export default function GoalDetails() {
  const { id } = useParams()

  const [goal, setGoal] = useState(null)
  const [milestoneTitle, setMilestoneTitle] = useState('')
  const [taskTitles, setTaskTitles] = useState({})
  const [evidence, setEvidence] = useState({})
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    api.get(`/goals/${id}/roadmap`)
      .then(setGoal)
      .catch(() => setError('Unable to load roadmap'))
  }, [id])

  async function performAction(action) {
    setError('')
    setBusy(true)

    try {
      await action()
      const data = await api.get(`/goals/${id}/roadmap`)
      setGoal(data)
    } catch {
      setError('Operation failed. Please try again.')
    } finally {
      setBusy(false)
    }
  }

  async function createMilestone(e) {
    e.preventDefault()

    await performAction(async () => {
      await api.post(`/milestones/goal/${id}`, {
        title: milestoneTitle
      })

      setMilestoneTitle('')
    })
  }

  async function createTask(e, milestoneId) {
    e.preventDefault()

    await performAction(async () => {
      await api.post(`/tasks/milestone/${milestoneId}`, {
        title: taskTitles[milestoneId]
      })

      setTaskTitles(prev => ({
        ...prev,
        [milestoneId]: ''
      }))
    })
  }

  async function completeTask(taskId) {
    const text = evidence[taskId]?.trim()

    if (!text) {
      setError('Enter evidence before completing the task.')
      return
    }

    await performAction(async () => {
      await api.put(`/tasks/${taskId}/complete`, {
        evidence: text
      })

      setEvidence(prev => ({
        ...prev,
        [taskId]: ''
      }))
    })
  }

  async function reopenTask(taskId) {
    await performAction(() =>
      api.put(`/tasks/${taskId}/reopen`)
    )
  }

  async function deleteTask(taskId) {
    if (!window.confirm('Delete this task?')) return

    await performAction(() =>
      api.delete(`/tasks/${taskId}`)
    )
  }

  async function deleteMilestone(milestoneId) {
    if (!window.confirm('Delete this milestone and its tasks?')) {
      return
    }

    await performAction(() =>
      api.delete(`/milestones/${milestoneId}`)
    )
  }

  if (!goal) {
    return (
      <div>
        <Link to="/goals" className="text-indigo-600">
          Back to goals
        </Link>

        <p className="mt-4">
          {error || 'Loading roadmap...'}
        </p>
      </div>
    )
  }

  return (
    <div className="max-w-5xl mx-auto">

      <Link to="/goals" className="text-indigo-600">
        ← Back to goals
      </Link>

      <h1 className="text-3xl font-bold mt-4 break-words">
        {goal.title}
      </h1>

     <Link
       to={`/goals/${id}/mistakes`}
       className="inline-block bg-indigo-600 text-white px-5 py-3 rounded-lg mt-5"
     >
       Manage learning mistakes
     </Link>

      <div className="bg-white rounded-xl border border-slate-200 p-6 mt-6">
        <div className="flex justify-between">
          <h2 className="font-semibold">Overall progress</h2>
          <span>{goal.progress}%</span>
        </div>

        <div className="bg-slate-200 h-3 rounded-full mt-3 overflow-hidden">
          <div
            className="bg-indigo-600 h-full"
            style={{ width: `${goal.progress}%` }}
          />
        </div>

        <p className="text-sm text-slate-500 mt-3">
          {goal.completedTasks} of {goal.totalTasks} tasks completed
        </p>
      </div>

      {error && (
        <p role="alert" className="text-red-600 mt-4">
          {error}
        </p>
      )}

      <form
        onSubmit={createMilestone}
        className="bg-white rounded-xl border border-slate-200 p-6 mt-6"
      >
        <h2 className="text-xl font-semibold mb-4">
          Add milestone
        </h2>

        <div className="flex flex-col sm:flex-row gap-3">
          <input
            value={milestoneTitle}
            onChange={e => setMilestoneTitle(e.target.value)}
            placeholder="Example: Java collections"
            aria-label="Milestone title"
            maxLength={150}
            required
            className="flex-1 border border-slate-300 p-3 rounded-lg"
          />

          <button
            disabled={busy}
            className="bg-indigo-600 text-white px-5 py-3 rounded-lg disabled:opacity-50"
          >
            Add milestone
          </button>
        </div>
      </form>

      <div className="space-y-6 mt-6">

        {goal.milestones.map(milestone => (
          <section
            key={milestone.id}
            className="bg-white rounded-xl border border-slate-200 p-6"
          >
            <div className="flex justify-between items-start gap-4">
              <div>
                <h2 className="text-xl font-bold">
                  {milestone.title}
                </h2>

                <p className="text-sm text-slate-500 mt-1">
                  {milestone.progress}% completed
                </p>
              </div>

              <button
                disabled={busy}
                onClick={() => deleteMilestone(milestone.id)}
                className="text-red-600"
              >
                Delete
              </button>
            </div>

            <form
              onSubmit={e => createTask(e, milestone.id)}
              className="flex flex-col sm:flex-row gap-3 mt-5"
            >
              <input
                value={taskTitles[milestone.id] || ''}
                onChange={e =>
                  setTaskTitles(prev => ({
                    ...prev,
                    [milestone.id]: e.target.value
                  }))
                }
                placeholder="Add a learning task"
                aria-label="Task title"
                maxLength={200}
                required
                className="flex-1 border border-slate-300 p-3 rounded-lg"
              />

              <button
                disabled={busy}
                className="bg-slate-900 text-white px-4 py-3 rounded-lg disabled:opacity-50"
              >
                Add task
              </button>
            </form>

            <div className="space-y-4 mt-5">

              {milestone.tasks.map(task => (
                <div
                  key={task.id}
                  className="border border-slate-200 rounded-lg p-4"
                >
                  <div className="flex justify-between gap-3">
                    <h3 className="font-semibold break-words">
                      {task.title}
                    </h3>

                    <span className={
                      task.completed
                        ? 'text-green-600 text-sm'
                        : 'text-amber-600 text-sm'
                    }>
                      {task.completed ? 'Completed' : 'Pending'}
                    </span>
                  </div>

                  {task.completed ? (
                    <div className="mt-3">

                      <p className="text-sm text-slate-600 whitespace-pre-wrap break-words">
                        Evidence: {task.evidence}
                      </p>

                      <button
                        disabled={busy}
                        onClick={() => reopenTask(task.id)}
                        className="text-indigo-600 mt-3"
                      >
                        Reopen task
                      </button>

                    </div>
                  ) : (
                    <div className="mt-3">

                      <textarea
                        value={evidence[task.id] ?? task.evidence ?? ''}
                        onChange={e =>
                          setEvidence(prev => ({
                            ...prev,
                            [task.id]: e.target.value
                          }))
                        }
                        placeholder="What did you learn or implement?"
                        aria-label="Completion evidence"
                        maxLength={3000}
                        rows={2}
                        className="w-full border border-slate-300 p-3 rounded-lg"
                      />

                      <button
                        disabled={busy}
                        onClick={() => {
                          if (evidence[task.id] === undefined && task.evidence) {
                            performAction(() =>
                              api.put(`/tasks/${task.id}/complete`, {
                                evidence: task.evidence
                              })
                            )
                          } else {
                            completeTask(task.id)
                          }
                        }}
                        className="bg-green-600 text-white px-4 py-2 rounded-lg mt-2 disabled:opacity-50"
                      >
                        Mark completed
                      </button>

                    </div>
                  )}

                  <button
                    disabled={busy}
                    onClick={() => deleteTask(task.id)}
                    className="text-red-600 text-sm ml-3"
                  >
                    Delete task
                  </button>

                </div>
              ))}

            </div>

          </section>
        ))}

      </div>

    </div>
  )
}