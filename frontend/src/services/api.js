export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

async function request(path, options = {}) {
  const method = options.method || 'GET'
  const headers = new Headers(options.headers)

  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
    const csrfResponse = await fetch('/api/auth/csrf', {
      credentials: 'same-origin'
    })

    if (!csrfResponse.ok) {
      throw new ApiError(
        'Unable to obtain CSRF token',
        csrfResponse.status
      )
    }

    const csrf = await csrfResponse.json()
    headers.set(csrf.headerName, csrf.token)
  }

  const response = await fetch(`/api${path}`, {
    ...options,
    method,
    headers,
    credentials: 'same-origin'
  })

  if (!response.ok) {
    throw new ApiError(
      `Request failed: ${response.status}`,
      response.status
    )
  }

  if (response.status === 204) {
    return null
  }

  const contentType = response.headers.get('content-type')

  if (contentType?.includes('application/json')) {
    return response.json()
  }

  return response.text()
}

export function getErrorMessage(error, fallback) {
  if (error instanceof TypeError) {
    return 'Unable to connect to the server. Check your connection and try again.'
  }

  switch (error?.status) {
    case 429:
      return 'Too many requests. Please wait one minute and try again.'

    case 403:
      return 'Your request could not be authorized. Refresh the page and try again.'

    case 500:
    case 502:
    case 503:
    case 504:
      return 'The server is temporarily unavailable. Please try again later.'

    default:
      return fallback
  }
}

export const api = {
  get: (path) => request(path),

  post: (path, data) => request(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  }),

  put: (path, data) => request(path, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  }),

  delete: (path) => request(path, {
    method: 'DELETE'
  }),

  login: (username, password) => request('/auth/login', {
    method: 'POST',
    body: new URLSearchParams({ username, password })
  }),

  logout: () => request('/auth/logout', {
    method: 'POST'
  })
}