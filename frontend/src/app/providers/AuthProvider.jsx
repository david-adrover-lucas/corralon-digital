import { useCallback, useEffect, useState } from 'react'
import { AuthContext } from '../../features/autenticacion/context/authContext.js'
import { cerrarSesion as cerrarSesionApi, iniciarSesion as iniciarSesionApi, obtenerSesion } from '../../features/autenticacion/services/autenticacionService.js'

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [cargando, setCargando] = useState(true)

  useEffect(() => {
    let activo = true
    obtenerSesion()
      .then((sesion) => { if (activo) setUsuario(sesion) })
      .catch(() => { if (activo) setUsuario(null) })
      .finally(() => { if (activo) setCargando(false) })
    return () => { activo = false }
  }, [])

  useEffect(() => {
    function invalidarSesion() {
      setUsuario(null)
    }
    window.addEventListener('auth:expired', invalidarSesion)
    return () => window.removeEventListener('auth:expired', invalidarSesion)
  }, [])

  async function iniciarSesion(datos) {
    const sesion = await iniciarSesionApi(datos)
    setUsuario(sesion)
    return sesion
  }

  async function actualizarSesion() {
    const sesion = await obtenerSesion()
    setUsuario(sesion)
    return sesion
  }

  async function cerrarSesion() {
    await cerrarSesionApi()
    setUsuario(null)
  }

  const actualizarUsuario = useCallback((perfil) => {
    setUsuario((actual) => actual ? {
      ...actual,
      nombre: perfil.nombreCompleto ?? actual.nombre,
      email: perfil.email ?? actual.email,
      fotoUrl: perfil.fotoUrl ?? actual.fotoUrl,
    } : actual)
  }, [])

  return <AuthContext.Provider value={{ usuario, cargando, iniciarSesion, cerrarSesion, actualizarSesion, actualizarUsuario }}>{children}</AuthContext.Provider>
}
