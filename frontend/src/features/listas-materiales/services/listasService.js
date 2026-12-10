import { apiDelete, apiGet, apiPost } from '../../../services/apiClient.js'

export const listarMisListas = () => apiGet('/flujo/comprador/listas')
export const crearLista = (nombre) => apiPost('/flujo/comprador/listas', { nombre, origen: 'MANUAL' })
export const agregarItemLista = (idLista, item) => apiPost(`/flujo/comprador/listas/${idLista}/items`, item)
export const quitarItemLista = (idLista, idItem) => apiDelete(`/flujo/comprador/listas/${idLista}/items/${idItem}`)
export const retirarPublicacionLista = (idLista) => apiDelete(`/flujo/comprador/listas/${idLista}/publicacion`)
export const enviarListaACotizar = (idLista) =>
  apiPost(`/flujo/comprador/listas/${idLista}/solicitar-cotizaciones`, {})
