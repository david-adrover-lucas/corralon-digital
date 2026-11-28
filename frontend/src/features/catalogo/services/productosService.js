import { apiGet } from '../../../services/apiClient.js'

export function listarProductos() {
  return apiGet('/productos')
}
