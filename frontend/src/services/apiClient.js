export const API_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/$/, '')

function avisarSesionVencida() {
  if (typeof window !== 'undefined') window.dispatchEvent(new Event('auth:expired'))
}

async function request(path, options = {}) {
  const method = (options.method ?? 'GET').toUpperCase()
  const headers = {
    Accept: 'application/json',
    ...options.headers,
  }

  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
    const csrfResponse = await fetch(`${API_URL}/auth/csrf`, { credentials: 'include' })
    if (!csrfResponse.ok) throw new Error('No se pudo preparar la solicitud segura.')
    const { token } = await csrfResponse.json()
    headers['X-CSRF-TOKEN'] = token
  }

  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    method,
    credentials: 'include',
    headers,
  })

  if (!response.ok) {
    let sesionVencida = response.status === 401
    if (response.status === 403) {
      try {
        const sesion = await fetch(`${API_URL}/auth/session`, {
          credentials: 'include',
          headers: { Accept: 'application/json' },
        })
        sesionVencida = sesion.status === 401
      } catch {
        // Se conserva el error original si no se puede consultar la sesión.
      }
    }
    if (sesionVencida) avisarSesionVencida()
    let detail = ''
    try {
      const body = await response.json()
      detail = body.detail ?? body.message ?? ''
    } catch {
      // El backend puede responder con un cuerpo vacío o que no sea JSON.
    }
    const mensajeError = detail || (response.status === 403
      ? `Acceso rechazado al ejecutar ${method} ${path} (403).`
      : `La solicitud falló (${response.status})`)
    const error = new Error(mensajeError)
    error.status = response.status
    throw error
  }

  if (response.status === 204) return null
  return response.json()
}

export function apiGet(path) {
  return request(path, { headers: { Accept: 'application/json' } })
}

export function apiPost(path, body) {
  return request(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
}

export function apiPut(path, body) {
  return request(path, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
}

export function apiPatch(path, body) {
  return request(path, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
}

export function apiUpload(path, formData) {
  return request(path, { method: 'POST', body: formData })
}

export function apiDelete(path) {
  return request(path, { method: 'DELETE' })
}
