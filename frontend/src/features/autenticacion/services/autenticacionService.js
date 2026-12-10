import { apiPost } from '../../../services/apiClient.js'

export function registrarCuenta(datos) {
  return apiPost('/auth/registro', datos)
}

export function iniciarSesion(datos) {
  return apiPost('/auth/login', datos)
}

export async function obtenerSesion() {
  const response = await fetch(`${(import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/$/, '')}/auth/session`, {
    credentials: 'include',
    headers: { Accept: 'application/json' },
  })
  if (!response.ok) throw new Error('No hay una sesión activa.')
  return response.json()
}

export async function cerrarSesion() {
  const API_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/$/, '')
  const csrfResponse = await fetch(`${API_URL}/auth/csrf`, { credentials: 'include' })
  const { token } = await csrfResponse.json()
  const response = await fetch(`${API_URL}/auth/logout`, {
    method: 'POST',
    credentials: 'include',
    headers: { Accept: 'application/json', 'X-CSRF-TOKEN': token },
  })
  if (!response.ok) throw new Error('No se pudo cerrar la sesión.')
}
