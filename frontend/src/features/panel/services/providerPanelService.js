import { apiGet } from '../../../services/apiClient.js'

export const obtenerResumenProveedor = (dias = 7) => apiGet(`/flujo/proveedor/resumen?dias=${dias}`)
