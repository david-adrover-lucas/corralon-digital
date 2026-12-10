import { apiGet, apiPost } from '../../../services/apiClient.js'

export const listarSolicitudesDisponibles = () => apiGet('/flujo/proveedor/solicitudes')
export const publicarCotizacion = (idSolicitud, datos) =>
  apiPost(`/flujo/proveedor/solicitudes/${idSolicitud}/cotizaciones`, datos)
