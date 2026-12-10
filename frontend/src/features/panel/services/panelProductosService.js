import { apiDelete, apiGet, apiPatch, apiPost } from '../../../services/apiClient.js'

export const listarOfertasCatalogo = () => apiGet('/catalogo/ofertas')
export const comprarDirectamente = (idOferta, cantidad) => apiPost('/flujo/comprador/compras-directas', { items: [{ idOferta, cantidad }] })
export const listarMisPublicaciones = () => apiGet('/perfil/ofertas')
export const listarCategorias = () => apiGet('/categorias-material')
export const listarUnidades = () => apiGet('/unidades-medida')
export const publicarProducto = (datos) => apiPost('/perfil/ofertas', datos)
export const actualizarEstadoPublicacion = (id, activo) => apiPatch(`/perfil/ofertas/${id}`, { activo })
export const actualizarPrecioYStock = (id, datos) => apiPatch(`/perfil/ofertas/${id}/inventario`, datos)
export const obtenerEstadisticasProductos = (dias = 30) => apiGet(`/flujo/proveedor/productos/estadisticas?dias=${dias}`)
export const eliminarPublicacion = (id) => apiDelete(`/perfil/ofertas/${id}`)
