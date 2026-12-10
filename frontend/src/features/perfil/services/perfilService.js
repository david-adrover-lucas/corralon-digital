import { apiGet, apiPost, apiPut, apiUpload } from '../../../services/apiClient.js'

export const obtenerPerfil = () => apiGet('/perfil')
export const actualizarPerfil = (datos) => apiPut('/perfil', datos)
export const obtenerEmpresaPerfil = () => apiGet('/perfil/empresa')
export const agregarEmpresaAsociada = (datos) => apiPost('/perfil/empresa', datos)
export const solicitarCambioEmpresa = (datos) => apiPost('/perfil/empresa/cambios', datos)
export const cargarFotoPerfil = (archivo) => {
  const formData = new FormData()
  formData.append('archivo', archivo)
  return apiUpload('/perfil/foto', formData)
}
