import { apiGet, apiPatch, apiPost } from '../../../services/apiClient.js'

const BASE = '/soporte/conversaciones'

export const listarConversaciones = () => apiGet(BASE)
export const obtenerConversacion = (id) => apiGet(`${BASE}/${id}`)
export const crearConversacion = (datos) => apiPost(BASE, datos)
export const enviarMensaje = (id, mensaje) => apiPost(`${BASE}/${id}/mensajes`, { mensaje })
export const cambiarEstado = (id, estado) => apiPatch(`${BASE}/${id}/estado`, { estado })
