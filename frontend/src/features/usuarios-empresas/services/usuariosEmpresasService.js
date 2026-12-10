import { apiGet } from '../../../services/apiClient.js'

const BASE = '/admin/usuarios-empresas'

export function listarUsuariosEmpresas(filtros = {}) {
  const params = new URLSearchParams()
  Object.entries(filtros).forEach(([key, value]) => {
    if (value) params.set(key, value)
  })
  const query = params.toString()
  return apiGet(query ? `${BASE}?${query}` : BASE)
}

export function obtenerDetalleUsuario(id) {
  return apiGet(`${BASE}/${id}`)
}
