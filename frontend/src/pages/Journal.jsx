import { useEffect, useState } from 'react'
import { api } from '../services/api'

const emptyForm = {
  title: '',
  content: ''
}

export default function Journal() {
  const [posts, setPosts] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/posts')
      .then(setPosts)
      .catch(() => setError('Unable to load journal'))
      .finally(() => setLoading(false))
  }, [])

  async function loadPosts() {
    const data = await api.get('/posts')
    setPosts(data)
  }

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
    setBusy(true)

    try {
      if (editingId !== null) {
        await api.put(`/posts/${editingId}`, form)
      } else {
        await api.post('/posts', form)
      }

      resetForm()
      await loadPosts()

    } catch {
      setError('Unable to save journal entry')
    } finally {
      setBusy(false)
    }
  }

  function editPost(post) {
    setEditingId(post.id)

    setForm({
      title: post.title,
      content: post.content
    })

    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  async function deletePost(id) {
    if (!window.confirm('Delete this journal entry?')) return

    setError('')
    setBusy(true)

    try {
      await api.delete(`/posts/${id}`)

      if (editingId === id) {
        resetForm()
      }

      await loadPosts()

    } catch {
      setError('Unable to delete journal entry')
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="max-w-5xl mx-auto">

      <h1 className="text-3xl font-bold text-slate-900">
        Learning journal
      </h1>

      <p className="text-slate-500 mt-2 mb-6">
        Reflect on your learning and document your progress.
      </p>

      <div className="bg-indigo-50 border border-indigo-200 rounded-xl p-4 mb-6">
        <p className="text-indigo-700 text-sm">
          Your journal is private. Other users cannot access your entries.
        </p>
      </div>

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
          {editingId !== null ? 'Edit entry' : 'Write a journal entry'}
        </h2>

        <label htmlFor="journal-title" className="block font-medium mb-2">
          Title
        </label>

        <input
          id="journal-title"
          name="title"
          value={form.title}
          onChange={handleChange}
          placeholder="What did you learn today?"
          maxLength={150}
          required
          className="w-full border border-slate-300 rounded-lg p-3 mb-4"
        />

        <label htmlFor="journal-content" className="block font-medium mb-2">
          Learning notes
        </label>

        <textarea
          id="journal-content"
          name="content"
          value={form.content}
          onChange={handleChange}
          placeholder="Describe what you learned, challenges you faced and what you understood..."
          maxLength={20000}
          rows={8}
          required
          className="w-full border border-slate-300 rounded-lg p-3"
        />

        <p className="text-xs text-slate-400 text-right mt-2">
          {form.content.length} / 20000
        </p>

        <div className="flex gap-3 mt-4">

          <button
            disabled={busy}
            className="bg-indigo-600 text-white px-5 py-3 rounded-lg disabled:opacity-50"
          >
            {busy
              ? 'Saving...'
              : editingId !== null
                ? 'Update entry'
                : 'Save entry'}
          </button>

          {editingId !== null && (
            <button
              type="button"
              disabled={busy}
              onClick={resetForm}
              className="bg-slate-200 px-5 py-3 rounded-lg"
            >
              Cancel
            </button>
          )}

        </div>

      </form>

      <h2 className="text-xl font-semibold mt-8 mb-5">
        My journal entries ({posts.length})
      </h2>

      {loading && <p>Loading journal...</p>}

      {!loading && posts.length === 0 && !error && (
        <div className="bg-white border border-slate-200 rounded-xl p-8 text-center">

          <h3 className="text-xl font-semibold">
            Your journal is empty
          </h3>

          <p className="text-slate-500 mt-2">
            Write your first entry to document your learning journey.
          </p>

        </div>
      )}

      <div className="space-y-5">

        {posts.map(post => (
          <article
            key={post.id}
            className="bg-white border border-slate-200 rounded-xl p-6"
          >

            <h3 className="text-xl font-bold break-words">
              {post.title}
            </h3>

            <p className="text-slate-700 mt-4 whitespace-pre-wrap break-words leading-relaxed">
              {post.content}
            </p>

            {post.editable && (
              <div className="flex gap-5 mt-5 border-t border-slate-100 pt-4">

                <button
                  disabled={busy}
                  onClick={() => editPost(post)}
                  className="text-indigo-600 font-medium"
                >
                  Edit
                </button>

                <button
                  disabled={busy}
                  onClick={() => deletePost(post.id)}
                  className="text-red-600 font-medium"
                >
                  Delete
                </button>

              </div>
            )}

          </article>
        ))}

      </div>

    </div>
  )
}