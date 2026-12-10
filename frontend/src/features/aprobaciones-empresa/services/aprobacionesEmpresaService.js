import { apiGet, apiPost } from '../../../services/apiClient.js'

export const listarCambiosPendientes = () => apiGet('/admin/solicitudes-cambio-empresa')
export const resolverCambioEmpresa = (id, decision, motivo) =>
  apiPost(`/admin/solicitudes-cambio-empresa/${id}/resolver`, { decision, motivo })

export const listarEmpresasPendientes = () => apiGet('/admin/empresas-pendientes')
export const resolverEmpresaPendiente = (id, decision, motivo) =>
  apiPost(`/admin/empresas-pendientes/${id}/resolver`, { decision, motivo })
