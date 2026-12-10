import { apiGet, apiPatch, apiPost } from '../../../services/apiClient.js'

const BASE = '/perfil/promociones'

export const listarMisPromociones = () => apiGet(BASE)
export const crearPromocion = (datos) => apiPost(BASE, datos)
export const cambiarEstadoPromocion = (id, activa) => apiPatch(`${BASE}/${id}/estado`, { activa })
