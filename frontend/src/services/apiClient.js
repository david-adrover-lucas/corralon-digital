const API_URL = import.meta.env.VITE_API_URL?.replace(/\/$/, '') ?? ''

export async function apiGet(path) {
  const response = await fetch(`${API_URL}${path}`, {
    headers: { Accept: 'application/json' },
  })

  if (!response.ok) {
    throw new Error(`La solicitud falló (${response.status})`)
  }

  return response.json()
}
