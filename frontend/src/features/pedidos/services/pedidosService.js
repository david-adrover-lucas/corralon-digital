import { apiGet, apiPatch } from '../../../services/apiClient.js'

export const listarPedidosComprador = () => apiGet('/flujo/comprador/pedidos')
export const listarPedidosProveedor = () => apiGet('/flujo/proveedor/pedidos')
export const cancelarOrdenComprador = (id) => apiPatch(`/flujo/comprador/pedidos/${id}/cancelar`, {})
export const decidirOrdenProveedor = (id, decision) =>
  apiPatch(`/flujo/proveedor/pedidos/${id}/decision`, { decision })
