import { useContext, useState } from 'react'
import { NavLink, Outlet } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'

export default function Layout() {
  const { user, logout } = useContext(AuthContext)
  const [error, setError] = useState('')

  const links = [
    { name: 'Dashboard', path: '/dashboard' },
    { name: 'Learning goals', path: '/goals' },
    { name: 'DSA practice', path: '/practice' },
    { name: 'Spaced revision', path: '/revisions' },
    { name: 'Learning journal', path: '/journal' }
  ]

  async function handleLogout() {
    try {
      await logout()
    } catch {
      setError('Logout failed. Please try again.')
    }
  }

  return (
    <div className="min-h-screen bg-slate-100 flex flex-col md:flex-row">

      <aside className="w-full md:w-64 bg-slate-900 text-white p-6 flex flex-col">

        <h1 className="text-3xl font-bold text-indigo-400">
          SkillRoute
        </h1>

        <p className="text-sm text-slate-400 mt-2">
          Turn learning into real skills.
        </p>

        <nav className="mt-10 space-y-2">

          {links.map(link => (
            <NavLink
              key={link.path}
              to={link.path}
              className={({ isActive }) =>
                `block px-4 py-3 rounded-lg ${
                  isActive
                    ? 'bg-indigo-600 text-white'
                    : 'text-slate-300 hover:bg-slate-800'
                }`
              }
            >
              {link.name}
            </NavLink>
          ))}

        </nav>

        <div className="mt-auto pt-10">

          <p className="text-sm text-slate-400 break-all mb-4">
            {user?.username}
          </p>

          {error && (
            <p role="alert" className="text-red-400 mb-3">
              {error}
            </p>
          )}

          <button
            onClick={handleLogout}
            className="w-full bg-slate-800 hover:bg-slate-700 p-3 rounded-lg"
          >
            Logout
          </button>

        </div>

      </aside>

      <main className="flex-1 min-w-0 p-6 md:p-8">
        <Outlet />
      </main>

    </div>
  )
}