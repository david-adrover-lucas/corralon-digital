import { apiGet, apiPatch } from '../../../services/apiClient.js'

export const listarCotizacionesComprador = () => apiGet('/flujo/comprador/cotizaciones')
export const decidirCotizacion = (id, decision) =>
  apiPatch(`/flujo/comprador/cotizaciones/${id}/decision`, { decision })
