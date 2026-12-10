import { apiGet } from '../../../services/apiClient.js'

export const obtenerResumenAdmin = () => apiGet('/admin/panel/resumen')
